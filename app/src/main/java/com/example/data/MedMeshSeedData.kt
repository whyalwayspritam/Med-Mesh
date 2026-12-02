package com.example.data

import com.example.model.*

object MedMeshSeedData {

    val activePatientPills = listOf("Telma 40 (Telmisartan)", "Glycomet 500 (Metformin)", "Ecosprin 75 (Aspirin)")

    val presetMedicines: List<MedicineAnalysis> = listOf(
        MedicineAnalysis(
            id = "dolo_650",
            brandName = "Dolo 650 Tablet",
            saltComposition = "Paracetamol IP 650 mg",
            manufacturer = "Micro Labs Ltd",
            stripUnits = 15,
            brandPricePerTab = 2.25,
            janAushadhiName = "Jan Aushadhi Paracetamol 650",
            janAushadhiPerTab = 0.65,
            topGenericName = "Pacimol 650 / Calpol 650",
            topGenericPerTab = 1.40,
            defaultMonthlyTabs = 20,
            explanationsByLang = mapOf(
                AppLanguage.ENGLISH to "Fever reducer and mild-to-moderate pain reliever. Take 1 tablet after food every 6–8 hours if fever exceeds 100°F. Max 3 tablets/day unless advised.",
                AppLanguage.HINDI to "बुखार और शरीर दर्द कम करने की दवा। खाना खाने के बाद 1 गोली हर 6–8 घंटे में लें (दिन में अधिकतम 3 गोलियां)।",
                AppLanguage.GUJARATI to "તાવ અને શરીરનો દુખાવો ઘટાડવાની દવા. જમ્યા પછી દર 6–8 કલાકે 1 ગોળી લો (દિવસમાં વધુમાં વધુ 3 ગોળી).",
                AppLanguage.MARATHI to "ताप आणि अंगदुखी कमी करणारी गोळी. जेवणानंतर दर 6–8 तासांनी 1 गोळी घ्या (दिवसातून कमाल 3 गोळ्या)."
            ),
            duplicateSaltWarning = null,
            drugFoodAlcoholClash = "Avoid alcohol: increases liver stress (hepatotoxicity) with Paracetamol 650 mg.",
            pregnancyLactationNote = "Generally considered first-line option in pregnancy & lactation at lowest effective dose when cleared by OB-GYN.",
            pediatricWeightRule = "Do NOT give 650 mg adult tablet to children <40 kg. Pediatric dose: 15 mg/kg/dose (syrup preferred).",
            interactions = listOf(
                InteractionCheck("Safe with Telma 40 & Glycomet", "No clinically significant interaction with your BP or diabetes pills.", AlertSeverity.SAFE),
                InteractionCheck("Caution with Ecosprin 75", "Keep total daily NSAID/analgesic load monitored; Paracetamol is safer than Ibuprofen with Aspirin.", AlertSeverity.CAUTION)
            ),
            doctorSwitchCardText = "Hello Doctor, I was prescribed Dolo 650 (Paracetamol 650 mg @ ₹2.25/tab). May I switch to Jan Aushadhi Paracetamol 650 mg (₹0.65/tab) with identical IP composition? Generated via MedMesh."
        ),
        MedicineAnalysis(
            id = "pan_d",
            brandName = "Pan-D Capsule PR",
            saltComposition = "Pantoprazole 40 mg + Domperidone 30 mg SR",
            manufacturer = "Alkem Laboratories",
            stripUnits = 15,
            brandPricePerTab = 14.20,
            janAushadhiName = "Jan Aushadhi Pantoprazole + Domperidone",
            janAushadhiPerTab = 2.40,
            topGenericName = "Pantosec-D SR (Cipla)",
            topGenericPerTab = 7.80,
            defaultMonthlyTabs = 30,
            explanationsByLang = mapOf(
                AppLanguage.ENGLISH to "Acidity, acid reflux, and nausea relief. Swallow 1 capsule whole 30–45 minutes before breakfast on an empty stomach. Do not crush.",
                AppLanguage.HINDI to "एसिडिटी, गैस और मतली की दवा। सुबह नाश्ते से 30–45 मिनट पहले खाली पेट 1 कैप्सूल पूरा निगलें।",
                AppLanguage.GUJARATI to "એસિડિટી અને ઉબકા માટેની કેપ્સ્યુલ. સવારે નાસ્તાના 30–45 મિનિટ પહેલાં ખાલી પેટે આખી ગળી જાઓ.",
                AppLanguage.MARATHI to "अॅसिडिटी आणि मळमळ कमी करणारी कॅप्सूल. सकाळी नाश्त्याच्या 30–45 मिनिटे आधी रिकाम्या पोटी 1 कॅप्सूल घ्या."
            ),
            duplicateSaltWarning = "Watch for hidden Pantoprazole/Rabeprazole in other gastric prescriptions to avoid duplicate PPI therapy.",
            drugFoodAlcoholClash = "Take 30 min before meal for peak acid suppression. Avoid spicy fried foods & late caffeine.",
            pregnancyLactationNote = "Domperidone requires doctor review in pregnancy & cardiac QT-risk patients; Pantoprazole is caution-reviewed.",
            pediatricWeightRule = "Not recommended for children under 12 years or <35 kg without pediatric GI clearance.",
            interactions = listOf(
                InteractionCheck("Thyroid Timing Conflict", "If taking Levothyroxine, keep a strict 60-minute gap after thyroid pill before taking Pan-D.", AlertSeverity.CAUTION),
                InteractionCheck("Safe with Telma 40", "No direct interaction with Telmisartan; monitor magnesium on long-term PPI (>3 months).", AlertSeverity.SAFE)
            ),
            doctorSwitchCardText = "Hello Doctor, for my Pan-D Capsule PR (Pantoprazole 40mg + Domperidone 30mg @ ₹14.20/cap), may I switch to Jan Aushadhi equivalent (₹2.40/cap) or Pantosec-D SR (₹7.80/cap)? Generated via MedMesh."
        ),
        MedicineAnalysis(
            id = "augmentin_625",
            brandName = "Augmentin 625 Duo",
            saltComposition = "Amoxycillin 500 mg + Clavulanic Acid 125 mg",
            manufacturer = "GSK Pharmaceuticals",
            stripUnits = 10,
            brandPricePerTab = 22.40,
            janAushadhiName = "Jan Aushadhi Co-Amoxiclav 625",
            janAushadhiPerTab = 6.20,
            topGenericName = "Moxikind-CV 625 (Mankind)",
            topGenericPerTab = 12.90,
            defaultMonthlyTabs = 14,
            explanationsByLang = mapOf(
                AppLanguage.ENGLISH to "Broad-spectrum antibiotic for bacterial infections. Take at the start of a meal every 12 hours and complete the full prescribed course.",
                AppLanguage.HINDI to "बैक्टीरियल संक्रमण के लिए एंटीबायोटिक। हर 12 घंटे में भोजन की शुरुआत में लें और पूरा कोर्स अवश्य पूरा करें।",
                AppLanguage.GUJARATI to "બેક્ટેરિયલ ચેપ માટે એન્ટિબાયોટિક. દર 12 કલાકે જમવાની શરૂઆતમાં લો અને પૂરો કોર્સ પૂર્ણ કરો.",
                AppLanguage.MARATHI to "बॅक्टेरियाच्या संसर्गासाठी अँटीबायोटिक. दर 12 तासांनी जेवणाच्या सुरुवातीला घ्या आणि पूर्ण कोर्स पूर्ण करा."
            ),
            duplicateSaltWarning = "Verify no other Penicillin/Cephalosporin antibiotic is active; avoid self-stopping early to prevent AMR resistance.",
            drugFoodAlcoholClash = "Take at the start of a meal to reduce stomach upset & diarrhea. Avoid alcohol during antibiotic course.",
            pregnancyLactationNote = "Category B: Amoxycillin-Clavulanate is commonly prescribed when clinically needed; confirm penicillin allergy first.",
            pediatricWeightRule = "625 mg tablet is for adults/adolescents >40 kg only. Children require weight-based Amoxycillin 25–45 mg/kg/day syrup.",
            interactions = listOf(
                InteractionCheck("Penicillin Allergy Check", "Do NOT take if you have any prior rash/anaphylaxis to Amoxycillin or Ampicillin.", AlertSeverity.DANGER),
                InteractionCheck("Gut Flora Caution", "Consider probiotic spacing (2 hrs apart) if loose stools occur.", AlertSeverity.CAUTION)
            ),
            doctorSwitchCardText = "Hello Doctor, for Augmentin 625 Duo (Amoxycillin 500mg + Clavulanate 125mg @ ₹22.40/tab), may I use Jan Aushadhi Co-Amoxiclav 625 (₹6.20/tab) or Moxikind-CV 625 (₹12.90/tab)? Generated via MedMesh."
        ),
        MedicineAnalysis(
            id = "telma_40",
            brandName = "Telma 40 Tablet",
            saltComposition = "Telmisartan IP 40 mg",
            manufacturer = "Glenmark Pharmaceuticals",
            stripUnits = 15,
            brandPricePerTab = 12.60,
            janAushadhiName = "Jan Aushadhi Telmisartan 40",
            janAushadhiPerTab = 1.35,
            topGenericName = "Telsartan 40 / Telmikind 40",
            topGenericPerTab = 4.90,
            defaultMonthlyTabs = 30,
            explanationsByLang = mapOf(
                AppLanguage.ENGLISH to "Daily blood pressure & kidney-protective ARB medication. Take at the same time each morning. Do not skip doses abruptly.",
                AppLanguage.HINDI to "ब्लड प्रेशर नियंत्रित करने की दैनिक दवा। रोज़ सुबह एक ही समय पर लें और बिना डॉक्टर की सलाह के बंद न करें।",
                AppLanguage.GUJARATI to "બ્લડ પ્રેશર નિયંત્રિત રાખવાની દૈનિક દવા. દરરોજ સવારે એક જ સમયે લો અને અચાનક બંધ ન કરશો.",
                AppLanguage.MARATHI to "रक्तदाब नियंत्रित ठेवणारी रोजची गोळी. दररोज सकाळी ठराविक वेळी घ्या आणि डॉक्टरांच्या सल्ल्याशिवाय बंद करू नका."
            ),
            duplicateSaltWarning = "DUPLICATE SALT ALERT: Telma 40 is ALREADY in your active daily pill list! Do not double-dose.",
            drugFoodAlcoholClash = "Avoid high-potassium salt substitutes & excess alcohol (can trigger dizziness/orthostatic drop).",
            pregnancyLactationNote = "CONTRAINDICATED IN PREGNANCY (FDA Boxed Warning): ARBs like Telmisartan can cause fetal renal harm.",
            pediatricWeightRule = "Not approved for routine pediatric use; specialist pediatric nephrology dosing only.",
            interactions = listOf(
                InteractionCheck("Duplicate Salt Detected", "Matches your active 'Telma 40 (Telmisartan)' regimen. Never take two strips simultaneously.", AlertSeverity.DANGER),
                InteractionCheck("Ecosprin 75 Interaction", "Chronic NSAID/high-dose Aspirin may blunt BP lowering; low-dose 75 mg is acceptable with BP monitoring.", AlertSeverity.CAUTION)
            ),
            doctorSwitchCardText = "Hello Doctor, I take Telma 40 (Telmisartan 40mg @ ₹12.60/tab) daily. May I switch to Jan Aushadhi Telmisartan 40mg (₹1.35/tab — saving ₹4,050/year) with next BP check? Generated via MedMesh."
        )
    )

    val sampleLabReportText = """
        Patient Panel: Metabolic & CBC Screen
        HbA1c: 6.9 % (Ref: 4.0 - 5.6 %)
        Fasting Blood Glucose: 128 mg/dL (Ref: 70 - 99 mg/dL)
        Hemoglobin: 11.2 g/dL (Ref: 13.0 - 17.0 g/dL)
        LDL Cholesterol: 144 mg/dL (Ref: < 100 mg/dL)
        TSH (Thyroid): 3.1 uIU/mL (Ref: 0.4 - 4.5 uIU/mL)
        Serum Creatinine: 0.94 mg/dL (Ref: 0.7 - 1.3 mg/dL)
    """.trimIndent()

    val sampleLabAnalysis = LabReportAnalysis(
        reportTitle = "Comprehensive Metabolic & CBC Summary",
        overallSummary = "3 markers are slightly out of range: HbA1c & fasting glucose show mild glycemic drift, LDL cholesterol is borderline elevated, and Hemoglobin indicates mild anemia. Kidney & thyroid function look normal.",
        markers = listOf(
            LabMarker("HbA1c", "6.9", "%", "4.0 - 5.6%", MarkerStatus.HIGH, "3-month sugar average is slightly above 6.5% target; review Glycomet timing & evening carb load."),
            LabMarker("Fasting Glucose", "128", "mg/dL", "70 - 99 mg/dL", MarkerStatus.HIGH, "Elevated morning fasting glucose; pair with 15-min post-dinner walk."),
            LabMarker("Hemoglobin", "11.2", "g/dL", "13.0 - 17.0 g/dL", MarkerStatus.LOW, "Mildly low oxygen-carrying protein; discuss iron/B12 profile with physician."),
            LabMarker("LDL Cholesterol", "144", "mg/dL", "< 100 mg/dL", MarkerStatus.HIGH, "Elevated 'bad' cholesterol; ask doctor if lipid control diet or statin review is needed."),
            LabMarker("TSH (Thyroid)", "3.1", "uIU/mL", "0.4 - 4.5 uIU/mL", MarkerStatus.NORMAL, "Thyroid hormone regulation is within healthy clinical limits."),
            LabMarker("Serum Creatinine", "0.94", "mg/dL", "0.7 - 1.3 mg/dL", MarkerStatus.NORMAL, "Kidney filtration marker is stable and normal.")
        ),
        actionChecklist = listOf(
            "Share HbA1c 6.9% & LDL 144 mg/dL in your 1-Page Doctor Visit Prep summary",
            "Check Vitamin B12 & Ferritin before starting any iron supplement",
            "Keep taking Telma 40 & Glycomet 500 as prescribed; do not self-adjust dose"
        ),
        engineLabel = "Gemini 3.8 Flash + Groq 120B",
        latencyMs = 185L,
        isLiveApi = false
    )

    val outbreakAlerts = listOf(
        OutbreakAlert(
            id = "alert_dengue",
            pinCode = "PIN 400050 • Bandra West",
            headline = "Viral fever & dengue platelet-care demand up 28% in your area",
            detail = "Stay hydrated with ORS, use mosquito protection, and avoid self-medicating Ibuprofen/Aspirin if platelet drop is suspected.",
            severity = AlertSeverity.CAUTION,
            tag = "LOCAL OUTBREAK RADAR"
        ),
        OutbreakAlert(
            id = "alert_aqi",
            pinCode = "AQI 178 • Moderate-Poor",
            headline = "Evening PM2.5 & pollen spike — Asthma/COPD rescue inhaler check",
            detail = "Keep Levosalbutamol/Budesonide inhaler spacer ready before evening walks.",
            severity = AlertSeverity.CAUTION,
            tag = "AQI INHALER GUARD"
        ),
        OutbreakAlert(
            id = "alert_camp",
            pinCode = "0.9 km • Holy Family Annex",
            headline = "Free Thalassemia & Blood Donation + Flu Vax Camp (Sun 9 AM–2 PM)",
            detail = "Walk-in ABHA QR check-in enabled; cold-chain verified vaccines available.",
            severity = AlertSeverity.SAFE,
            tag = "COMMUNITY CAMP"
        )
    )

    val pharmacyNodes = listOf(
        PharmacyNode(
            id = "ph_1",
            name = "Apollo MedPoint 24x7",
            distanceKm = 0.8,
            angleDeg = 35f,
            ringFraction = 0.25f,
            coldChainVerified = true,
            is24x7 = true,
            stockScore = "100% Match (3/3)",
            quoteTotalRs = 485,
            lockMinutesRemaining = 28,
            isLockedByUser = false,
            itemsInStock = listOf("Dolo 650", "Telma 40", "Insulin Glargine Pen"),
            etaMinutes = 14
        ),
        PharmacyNode(
            id = "ph_2",
            name = "Jan Aushadhi Kendra #42",
            distanceKm = 1.4,
            angleDeg = 140f,
            ringFraction = 0.44f,
            coldChainVerified = false,
            is24x7 = false,
            stockScore = "Generics Ready (2/3)",
            quoteTotalRs = 112,
            lockMinutesRemaining = 30,
            isLockedByUser = true,
            itemsInStock = listOf("Paracetamol 650", "Telmisartan 40"),
            etaMinutes = 18
        ),
        PharmacyNode(
            id = "ph_3",
            name = "Wellness Cold-Chain Hub",
            distanceKm = 2.1,
            angleDeg = 225f,
            ringFraction = 0.62f,
            coldChainVerified = true,
            is24x7 = true,
            stockScore = "Fridge Verified (2/3)",
            quoteTotalRs = 510,
            lockMinutesRemaining = 24,
            isLockedByUser = false,
            itemsInStock = listOf("Insulin Glargine Pen", "Portable O2 Can"),
            etaMinutes = 22
        ),
        PharmacyNode(
            id = "ph_4",
            name = "Sahyadri Night Chemist",
            distanceKm = 3.2,
            angleDeg = 305f,
            ringFraction = 0.80f,
            coldChainVerified = true,
            is24x7 = true,
            stockScore = "Emergency Stock (3/3)",
            quoteTotalRs = 498,
            lockMinutesRemaining = 26,
            isLockedByUser = false,
            itemsInStock = listOf("Augmentin 625", "Pan-D", "Nebulizer Respules"),
            etaMinutes = 26
        ),
        PharmacyNode(
            id = "ph_5",
            name = "Metro Care Pharmacy",
            distanceKm = 4.4,
            angleDeg = 85f,
            ringFraction = 0.92f,
            coldChainVerified = false,
            is24x7 = false,
            stockScore = "Partial Stock (1/3)",
            quoteTotalRs = 320,
            lockMinutesRemaining = 19,
            isLockedByUser = false,
            itemsInStock = listOf("Dolo 650", "ORS Tetra Packs"),
            etaMinutes = 32
        )
    )

    val smartCartSplit = SmartCartSplit(
        stop1Shop = "Jan Aushadhi Kendra #42 (1.4 km)",
        stop1Items = listOf("Telmisartan 40 (30 tabs)", "Paracetamol 650 (15 tabs)"),
        stop1Subtotal = 52,
        stop2Shop = "Wellness Cold-Chain Hub (2.1 km)",
        stop2Items = listOf("Insulin Glargine Cold-Pack (2–8°C)"),
        stop2Subtotal = 418,
        riderName = "Rohan K. • EV MedRider #19",
        totalEtaMin = 24,
        otpCode = "4829",
        discreetPackaging = true
    )

    val reverseBids = listOf(
        ReverseBidOffer(
            id = "bid_1",
            pharmacyName = "Jan Aushadhi + CareMart Combo",
            distanceKm = 1.4,
            discountPercent = 34,
            monthlyQuoteRs = 780,
            threeMonthPriceLock = true,
            gstInvoiceSupported = true,
            deliveryEta = "25 mins"
        ),
        ReverseBidOffer(
            id = "bid_2",
            pharmacyName = "Apollo MedPoint 24x7",
            distanceKm = 0.8,
            discountPercent = 22,
            monthlyQuoteRs = 945,
            threeMonthPriceLock = true,
            gstInvoiceSupported = true,
            deliveryEta = "15 mins"
        ),
        ReverseBidOffer(
            id = "bid_3",
            pharmacyName = "Sahyadri Night Chemist",
            distanceKm = 3.2,
            discountPercent = 26,
            monthlyQuoteRs = 890,
            threeMonthPriceLock = false,
            gstInvoiceSupported = true,
            deliveryEta = "30 mins"
        )
    )

    val cabinetItems = listOf(
        CabinetItem(
            id = "cab_1",
            name = "Telma 40 (Telmisartan)",
            salt = "Telmisartan 40 mg",
            tabletsLeft = 9,
            totalTablets = 15,
            daysToExpiry = 112,
            storageRule = "Store below 25°C, dry blister pack",
            ngoEligible = false
        ),
        CabinetItem(
            id = "cab_2",
            name = "Glycomet 500 SR",
            salt = "Metformin 500 mg",
            tabletsLeft = 18,
            totalTablets = 20,
            daysToExpiry = 24,
            storageRule = "Keep away from bathroom humidity",
            ngoEligible = true
        ),
        CabinetItem(
            id = "cab_3",
            name = "KofFree Cough Syrup 100ml",
            salt = "Dextromethorphan + CPM",
            tabletsLeft = 1,
            totalTablets = 1,
            daysToExpiry = 18,
            storageRule = "Cap tightly; check batch seal",
            cdscoRecallAlert = "CDSCO BATCH ALERT #MH-2026-884: Specific batch recalled for impurity check — do not consume if batch matches KF884.",
            ngoEligible = false
        ),
        CabinetItem(
            id = "cab_4",
            name = "Shelcal 500 (Unopened Strip)",
            salt = "Calcium 500mg + Vit D3",
            tabletsLeft = 15,
            totalTablets = 15,
            daysToExpiry = 29,
            storageRule = "Sealed strip • Eligible for Uday MedBank NGO",
            ngoEligible = true
        )
    )

    val initialVitals = listOf(
        VitalRecord("v_bp", "Blood Pressure", "128/82", "mmHg", "Today • 8:15 AM", AlertSeverity.SAFE),
        VitalRecord("v_sugar", "Fasting Sugar", "118", "mg/dL", "Today • 7:40 AM", AlertSeverity.CAUTION),
        VitalRecord("v_inhaler", "Inhaler Puffs", "2", "puffs/day", "Yesterday • 9:00 PM", AlertSeverity.SAFE),
        VitalRecord("v_thyroid", "Thyroid Fast Timer", "45", "min gap", "Today • 6:30 AM", AlertSeverity.SAFE)
    )

    val elderPillSchedule = listOf(
        ElderPillSlot(
            id = "ep_1",
            period = PillPeriod.MORNING,
            pillName = "Telma 40 (BP Tablet)",
            dosage = "1 Pink Oval Tablet",
            tabletsRemaining = 9,
            pillColorHex = 0xFFF472B6,
            pillShape = PillShape.OVAL,
            instructionsByLang = mapOf(
                AppLanguage.ENGLISH to "Morning BP tablet — take 1 after breakfast with water.",
                AppLanguage.HINDI to "सुबह की बीपी गोली — नाश्ते के बाद 1 गोली पानी के साथ लें।",
                AppLanguage.GUJARATI to "સવારની બીપીની ગોળી — નાસ્તા પછી 1 ગોળી પાણી સાથે લો.",
                AppLanguage.MARATHI to "सकाळची बीपी गोळी — नाश्त्यानंतर 1 गोळी पाण्यासोबत घ्या."
            ),
            taken = true
        ),
        ElderPillSlot(
            id = "ep_2",
            period = PillPeriod.AFTERNOON,
            pillName = "Glycomet 500 (Sugar)",
            dosage = "1 White Round Tablet",
            tabletsRemaining = 2,
            pillColorHex = 0xFFE5E7EB,
            pillShape = PillShape.ROUND,
            instructionsByLang = mapOf(
                AppLanguage.ENGLISH to "Afternoon sugar tablet — take 1 right after lunch. (LOW STOCK: 2 left!)",
                AppLanguage.HINDI to "दोपहर की शुगर गोली — खाने के तुरंत बाद 1 गोली लें। (सिर्फ 2 बची हैं!)",
                AppLanguage.GUJARATI to "બપોરની સુગરની ગોળી — જમ્યા પછી તરત 1 ગોળી લો. (ફક્ત 2 બાકી!)",
                AppLanguage.MARATHI to "दुपारची शुगर गोळी — जेवणानंतर लगेच 1 गोळी घ्या. (फक्त 2 शिल्लक!)"
            ),
            taken = false
        ),
        ElderPillSlot(
            id = "ep_3",
            period = PillPeriod.EVENING,
            pillName = "Ecosprin 75 (Heart)",
            dosage = "1 Gold Micro Tablet",
            tabletsRemaining = 11,
            pillColorHex = 0xFFFACC15,
            pillShape = PillShape.HALF_TAB,
            instructionsByLang = mapOf(
                AppLanguage.ENGLISH to "Evening heart-protection tablet — take 1 after evening tea/snack.",
                AppLanguage.HINDI to "शाम की हृदय सुरक्षा गोली — हल्के नाश्ते के बाद 1 गोली लें।",
                AppLanguage.GUJARATI to "સાંજની હૃદય સુરક્ષા ગોળી — હળવા નાસ્તા પછી 1 ગોળી લો.",
                AppLanguage.MARATHI to "संध्याकाळची हृदय संरक्षण गोळी — हलक्या नाश्त्यानंतर 1 गोळी घ्या."
            ),
            taken = false
        ),
        ElderPillSlot(
            id = "ep_4",
            period = PillPeriod.NIGHT,
            pillName = "Atorva 10 (Cholesterol)",
            dosage = "1 Cyan Capsule",
            tabletsRemaining = 14,
            pillColorHex = 0xFF06B6D4,
            pillShape = PillShape.CAPSULE,
            instructionsByLang = mapOf(
                AppLanguage.ENGLISH to "Night cholesterol pill — take 1 before sleeping.",
                AppLanguage.HINDI to "रात की कोलेस्ट्रॉल गोली — सोने से पहले 1 लें।",
                AppLanguage.GUJARATI to "રાતની કોલેસ્ટ્રોલ ગોળી — સૂતા પહેલાં 1 લો.",
                AppLanguage.MARATHI to "रात्रीची कोलेस्ट्रॉल गोळी — झोपण्यापूर्वी 1 घ्या."
            ),
            taken = false
        )
    )

    val initialCaregiverSync = CaregiverSyncState(
        caregiverName = "Aarav & Priya (Children)",
        relation = "Family Care Mesh • 2 Siblings Linked",
        lastSyncedText = "Synced 2 mins ago • Morning dose confirmed",
        missedDoseEscalationActive = true,
        sharedWalletBalanceRs = 2450,
        siblingSplitSummary = "Aarav ₹1,225 • Priya ₹1,225 (Auto-refill active)"
    )

    val initialIncomingPings = listOf(
        IncomingStockPing(
            id = "ping_101",
            patientToken = "SOS #MM-492 • PIN 400050",
            medicineQuery = "Human Actrapid Insulin 40 IU/ml + Needles",
            quantityText = "2 vials (2–8°C Cold-Chain)",
            distanceKm = 0.7,
            urgency = AlertSeverity.DANGER,
            coldChainRequired = true
        ),
        IncomingStockPing(
            id = "ping_102",
            patientToken = "PING #MM-489 • PIN 400050",
            medicineQuery = "Augmentin 625 Duo OR Co-Amoxiclav 625",
            quantityText = "1 strip (10 tabs)",
            distanceKm = 1.2,
            urgency = AlertSeverity.CAUTION,
            coldChainRequired = false
        ),
        IncomingStockPing(
            id = "ping_103",
            patientToken = "PING #MM-485 • PIN 400052",
            medicineQuery = "Portable Medical Oxygen Can (12L) + Pulse Ox",
            quantityText = "1 unit urgent",
            distanceKm = 2.4,
            urgency = AlertSeverity.DANGER,
            coldChainRequired = false
        )
    )

    val initialDeadStockListings = listOf(
        DeadStockListing(
            id = "ds_1",
            medicineName = "Montair LC (Montelukast + Levocetirizine)",
            batchNumber = "MLC-2604A",
            monthsToExpiry = 5,
            boxesAvailable = 18,
            mrpPerBoxRs = 210,
            wholesaleDiscountPct = 42,
            sellerPharmacy = "CarePlus Chemist (1.6 km)",
            distanceKm = 1.6
        ),
        DeadStockListing(
            id = "ds_2",
            medicineName = "Azithral 500 (Azithromycin 500 mg)",
            batchNumber = "AZ-2602C",
            monthsToExpiry = 4,
            boxesAvailable = 25,
            mrpPerBoxRs = 119,
            wholesaleDiscountPct = 48,
            sellerPharmacy = "Metro Care Pharmacy (2.9 km)",
            distanceKm = 2.9
        ),
        DeadStockListing(
            id = "ds_3",
            medicineName = "Budecort 200 Rotacaps",
            batchNumber = "BDC-2601X",
            monthsToExpiry = 6,
            boxesAvailable = 12,
            mrpPerBoxRs = 185,
            wholesaleDiscountPct = 38,
            sellerPharmacy = "Apollo MedPoint (0.8 km)",
            distanceKm = 0.8
        )
    )

    val seasonalForecasts = listOf(
        SeasonalForecast(
            id = "sf_1",
            category = "ORS, Paracetamol 650 & Platelet Care",
            spikePercent = 34,
            reason = "Post-monsoon viral & dengue clusters in PIN 400050",
            suggestedRestock = "Order +40 strips Jan Aushadhi Para 650 & Electral"
        ),
        SeasonalForecast(
            id = "sf_2",
            category = "Inhalers & Nebulizer Respules",
            spikePercent = 22,
            reason = "Evening AQI > 170 forecast for next 7 days",
            suggestedRestock = "Restock Budecort + Duolin Respules (+15 boxes)"
        )
    )

    val initialComplianceLogs = listOf(
        ComplianceLogEntry("cl_1", "Schedule H1", "Augmentin 625 Duo", "RX-88219 • Dr. Mehta", "10 tabs", "Today 09:42 AM"),
        ComplianceLogEntry("cl_2", "Schedule H", "Alprax 0.25 mg", "RX-88204 • Dr. Deshmukh", "15 tabs", "Today 08:15 AM"),
        ComplianceLogEntry("cl_3", "Schedule H1", "Azithral 500 mg", "RX-88190 • Dr. Kapoor", "5 tabs", "Yesterday 07:50 PM")
    )

    val ayurvedicInteractions = mapOf(
        "Ashwagandha" to InteractionCheck(
            "Ashwagandha + Telma 40 / Glycomet 500",
            "Caution: Ashwagandha can mildly lower blood glucose & blood pressure, potentially stacking with Metformin/Telmisartan. Monitor morning readings.",
            AlertSeverity.CAUTION
        ),
        "Giloy (Guduchi)" to InteractionCheck(
            "Giloy + Glycomet 500",
            "Caution: Giloy may potentiate hypoglycemic effect when combined with Metformin; check fasting sugar.",
            AlertSeverity.CAUTION
        ),
        "Turmeric / Curcumin High-Dose" to InteractionCheck(
            "Curcumin + Ecosprin 75 (Aspirin)",
            "DANGER — Bleeding Risk: High-dose Curcumin capsules inhibit platelet aggregation and increase bruising/bleeding risk with Aspirin.",
            AlertSeverity.DANGER
        ),
        "Triphala" to InteractionCheck(
            "Triphala + Active Meds",
            "Generally low interaction, but take 2 hours apart from thyroid or acidity tablets to avoid altered absorption.",
            AlertSeverity.SAFE
        )
    )
}
