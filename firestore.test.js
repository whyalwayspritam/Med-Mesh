const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "root_admin_uid";
const ADMIN_EMAIL = "amitafamily99@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("appConfig").doc("global").get());
  await assertFails(unauthDb.collection("adminReferences").doc("MM-ADM-2026").get());
});

test("Standard user: can create own USER profile but cannot self-assign ADMIN role or list other users", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  // Valid self-registration as USER
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Sharma",
      email: "alice@example.com",
      role: "USER",
      accountMode: "PATIENT",
      status: "ACTIVE",
      createdByAdmin: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Can read own profile
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Cannot list all users (PII protection)
  await assertFails(aliceDb.collection("users").get());

  // Cannot escalate own role to ADMIN
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot create a profile claiming role: ADMIN directly
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob Escalator",
      email: "bob@example.com",
      role: "ADMIN",
      accountMode: "PATIENT",
      status: "ACTIVE",
      createdByAdmin: false,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Email spoofing test: unverified email matching admin email is rejected", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofDb.collection("users").get());
  await assertFails(
    spoofDb.collection("adminReferences").doc("SPOOF-REF").set({
      code: "SPOOF-REF",
      label: "Spoof",
      active: true,
      createdByUid: "spoof_uid",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("Verified Admin: can create users, promote any user to ADMIN, create admin references, and update appConfig", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 5000);

  // Admin creates a new user record
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Sharma",
      email: "alice@example.com",
      role: "USER",
      accountMode: "PATIENT",
      status: "ACTIVE",
      createdByAdmin: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin lists all users
  await assertSucceeds(adminDb.collection("users").get());

  // Admin creates an Admin Reference code for Administrator login
  await assertSucceeds(
    adminDb.collection("adminReferences").doc("MM-ADM-2026").set({
      code: "MM-ADM-2026",
      label: "Main Admin Reference",
      active: true,
      createdByUid: ADMIN_UID,
      createdAt: now,
    })
  );

  // Admin promotes Alice directly to Administrator
  await assertSucceeds(
    adminDb.collection("admins").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@example.com",
      grantedBy: ADMIN_UID,
      createdAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Now Alice has Admin privileges to manage appConfig!
  await assertSucceeds(
    aliceDb.collection("appConfig").doc("global").set({
      configId: "global",
      maintenanceMode: false,
      allowNewRegistrations: true,
      enableGroqAi: true,
      enableGeminiVision: true,
      enableElderCareMode: true,
      enableChemistB2BMode: true,
      globalAnnouncement: "Polio & Flu drive active this weekend",
      outbreakAlertText: "Viral fever demand up 28%",
      updatedBy: ALICE_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Admin Reference redemption: authenticated user with valid active reference can become Admin; invalid reference fails", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    adminDb.collection("adminReferences").doc("MED-REF-99").set({
      code: "MED-REF-99",
      label: "Lab Coordinator",
      active: true,
      createdByUid: ADMIN_UID,
      createdAt: now,
    })
  );

  // Invalid code fails
  await assertFails(
    bobDb.collection("admins").doc(BOB_UID).set({
      uid: BOB_UID,
      email: "bob@example.com",
      referenceCode: "WRONG-CODE",
      grantedBy: "reference:WRONG-CODE",
      createdAt: now,
    })
  );

  // Valid active reference succeeds
  await assertSucceeds(
    bobDb.collection("admins").doc(BOB_UID).set({
      uid: BOB_UID,
      email: "bob@example.com",
      referenceCode: "MED-REF-99",
      grantedBy: "reference:MED-REF-99",
      createdAt: now,
    })
  );
});

test("Personal medicine vault: owner can add/read/delete own medicines; another user cannot access them", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("medicines").doc("med_1").set({
      id: "med_1",
      userId: ALICE_UID,
      name: "Dolo 650",
      salt: "Paracetamol 650 mg",
      dosage: "1 tab after food",
      period: "MORNING",
      tabletsLeft: 15,
      totalTablets: 15,
      daysToExpiry: 180,
      storageRule: "Store below 25°C",
      addToDailyGuard: true,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("medicines").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("medicines").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("medicines").doc("med_1").delete()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("medicines").doc("med_1").delete()
  );
});
