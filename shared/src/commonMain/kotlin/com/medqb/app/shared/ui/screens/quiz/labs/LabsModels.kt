package com.medqb.app.shared.ui.screens.quiz.labs

/**
 * The 4 official laboratory reference range categories:
 * Serum, Cerebrospinal, Blood, and Urine and BMI.
 */
enum class LabCategory(val displayName: String) {
    SERUM("Serum"),
    CEREBROSPINAL("Cerebrospinal"),
    BLOOD("Blood"),
    URINE_AND_BMI("Urine and BMI")
}

internal data class LabSection(
    val title: String,
    val referenceHeader: String = "Reference Range",
    val siHeader: String = "SI Reference",
    val rows: List<LabTableRow>,
)

internal sealed interface LabTableRow {
    data class GroupHeader(val title: String) : LabTableRow

    data class Entry(
        val analyte: String,
        val referenceRange: String,
        val siReference: String,
        val isIndented: Boolean = false,
        val isContinuation: Boolean = false,
    ) : LabTableRow
}

internal object LabReferenceData {

    fun sectionsFor(category: LabCategory): List<LabSection> = when (category) {
        LabCategory.SERUM -> listOf(SERUM_SECTION)
        LabCategory.BLOOD -> listOf(BLOOD_SECTION)
        LabCategory.URINE_AND_BMI -> listOf(URINE_SECTION, BMI_SECTION)
        LabCategory.CEREBROSPINAL -> listOf(CSF_SECTION)
    }

    private fun entry(
        analyte: String,
        referenceRange: String,
        siReference: String,
        indented: Boolean = false,
    ) = LabTableRow.Entry(
        analyte = analyte,
        referenceRange = referenceRange,
        siReference = siReference,
        isIndented = indented,
        isContinuation = false,
    )

    private fun cont(
        referenceRange: String,
        siReference: String,
        indented: Boolean = false,
    ) = LabTableRow.Entry(
        analyte = "",
        referenceRange = referenceRange,
        siReference = siReference,
        isIndented = indented,
        isContinuation = true,
    )

    private val SERUM_SECTION = LabSection(
        title = "Serum",
        rows = listOf(
            entry("Alanine aminotransferase (ALT)", "10–40 U/L", "10–40 U/L"),
            entry("Aspartate aminotransferase (AST)", "12–38 U/L", "12–38 U/L"),
            entry("Alkaline phosphatase", "25–100 U/L", "25–100 U/L"),
            entry("Amylase", "25–125 U/L", "25–125 U/L"),
            entry(
                "Bilirubin, Total // Direct",
                "0.1–1.0 mg/dL // 0.0–0.3 mg/dL",
                "2–17 µmol/L // 0–5 µmol/L",
            ),
            entry("Calcium", "8.4–10.2 mg/dL", "2.1–2.6 mmol/L"),
            LabTableRow.GroupHeader("Cholesterol"),
            entry(
                "Total",
                "Normal: <200 mg/dL // High: >240 mg/dL",
                "<5.2 mmol/L // >6.2 mmol/L",
                indented = true,
            ),
            entry("HDL", "40–60 mg/dL", "1.0–1.6 mmol/L", indented = true),
            entry("LDL", "<160 mg/dL", "<4.2 mmol/L", indented = true),
            entry(
                "Triglycerides",
                "Normal: <150 mg/dL // Borderline: 151–199 mg/dL",
                "<1.70 mmol/L // 1.71–2.25 mmol/L",
            ),
            entry(
                "Cortisol",
                "0800 h: 5–23 µg/dL // 1600 h: 3–15 µg/dL",
                "138–635 nmol/L // 82–413 nmol/L",
            ),
            cont("2000 h: <50% of 0800 h", "Fraction of 0800 h: <0.50"),
            entry("Creatine kinase", "Male: 25–90 U/L", "25–90 U/L"),
            cont("Female: 10–70 U/L", "10–70 U/L"),
            entry("Creatinine", "0.6–1.2 mg/dL", "53–106 µmol/L"),
            entry("Urea nitrogen", "7–18 mg/dL", "2.5–6.4 mmol/L"),
            entry("Creatinine clearance", "Male: 97–137 mL/min", "97–137 mL/min"),
            cont("Female: 88–128 mL/min", "88–128 mL/min"),
            LabTableRow.GroupHeader("Electrolytes, serum"),
            entry("Sodium (Na⁺)", "136–146 mEq/L", "136–146 mmol/L", indented = true),
            entry("Potassium (K⁺)", "3.5–5.0 mEq/L", "3.5–5.0 mmol/L", indented = true),
            entry("Chloride (Cl⁻)", "95–105 mEq/L", "95–105 mmol/L", indented = true),
            entry("Bicarbonate (HCO₃⁻)", "22–28 mEq/L", "22–28 mmol/L", indented = true),
            entry("Magnesium (Mg²⁺)", "1.5–2.0 mg/dL", "0.75–1.0 mmol/L", indented = true),
            entry("Ferritin", "Male: 20–250 ng/mL", "20–250 µg/L"),
            cont("Female: 10–120 ng/mL", "10–120 µg/L"),
            entry("Follicle-stimulating hormone", "Male: 4–25 mIU/mL", "4–25 IU/L"),
            cont("Female:", ""),
            cont("Premenopause: 4–30 mIU/mL", "4–30 IU/L", indented = true),
            cont("Midcycle peak: 10–90 mIU/mL", "10–90 IU/L", indented = true),
            cont("Postmenopause: 40–250 mIU/mL", "40–250 IU/L", indented = true),
            entry("Glucose", "Fasting: 70–100 mg/dL", "3.8–5.6 mmol/L"),
            cont("Random, non-fasting: <140 mg/dL", "<7.77 mmol/L"),
            entry("Growth hormone - arginine stimulation", "Fasting: <5 ng/mL", "<5 µg/L"),
            cont("Provocative stimuli: >7 ng/mL", ">7 µg/L"),
            entry("Iron", "Male: 65–175 µg/dL", "11.6–31.3 µmol/L"),
            cont("Female: 50–170 µg/dL", "9.0–30.4 µmol/L"),
            entry("Total iron-binding capacity", "250–400 µg/dL", "44.8–71.6 µmol/L"),
            entry("Transferrin", "200–360 mg/dL", "2.0–3.6 g/L"),
            entry("Lactate dehydrogenase", "45–200 U/L", "45–200 U/L"),
            entry("Lipase", "13–60 U/L", "13–60 U/L"),
            entry("Luteinizing hormone", "Male: 6–23 mIU/mL", "6–23 IU/L"),
            cont("Female:", ""),
            cont("Follicular phase: 5–30 mIU/mL", "5–30 IU/L", indented = true),
            cont("Midcycle: 75–150 mIU/mL", "75–150 IU/L", indented = true),
            cont("Postmenopause: 30–200 mIU/mL", "30–200 IU/L", indented = true),
            entry("Osmolality", "275–295 mOsmol/kg H₂O", "275–295 mOsmol/kg H₂O"),
            entry("Intact parathyroid hormone (PTH)", "10–60 pg/mL", "10–60 ng/L"),
            entry("Phosphorus (inorganic)", "3.0–4.5 mg/dL", "1.0–1.5 mmol/L"),
            entry("Prolactin (hPRL)", "Male: <17 ng/mL", "<17 µg/L"),
            cont("Female: <25 ng/mL", "<25 µg/L"),
            LabTableRow.GroupHeader("Proteins"),
            entry("Total", "6.0–7.8 g/dL", "60–78 g/L", indented = true),
            entry("Albumin", "3.5–5.5 g/dL", "35–55 g/L", indented = true),
            entry("Globulin", "2.3–3.5 g/dL", "23–35 g/L", indented = true),
            entry("Troponin I", "≤0.04 ng/mL", "≤0.04 µg/L"),
            entry("TSH", "0.4–4.0 µU/mL", "0.4–4.0 mIU/L"),
            entry(
                "Thyroidal iodine (¹²³I) uptake",
                "8%–30% of administered dose/24 h",
                "0.08–0.30/24 h",
            ),
            entry("Thyroxine (T4)", "5–12 µg/dL", "64–155 nmol/L"),
            entry("Free T4", "0.9–1.7 ng/dL", "12.0–21.9 pmol/L"),
            entry("Triiodothyronine (T3) (RIA)", "100–200 ng/dL", "1.5–3.1 nmol/L"),
            entry("Triiodothyronine (T3) resin uptake", "25%–35%", "0.25–0.35"),
            entry("Uric acid", "3.0–8.2 mg/dL", "0.18–0.48 mmol/L"),
            LabTableRow.GroupHeader("Immunoglobulins"),
            entry("IgA", "76–390 mg/dL", "0.76–3.90 g/L", indented = true),
            entry("IgE", "0–380 IU/mL", "0–380 kIU/L", indented = true),
            entry("IgG", "650–1500 mg/dL", "6.5–15.0 g/L", indented = true),
            entry("IgM", "50–300 mg/dL", "0.5–3.0 g/L", indented = true),
            LabTableRow.GroupHeader("Gases, arterial blood (room air)"),
            entry("pH", "7.35–7.45", "[H⁺] 36–44 nmol/L", indented = true),
            entry("Pco₂", "33–45 mm Hg", "4.4–5.9 kPa", indented = true),
            entry("Po₂", "75–105 mm Hg", "10.0–14.0 kPa", indented = true),
        ),
    )

    private val BLOOD_SECTION = LabSection(
        title = "Hematologic",
        rows = listOf(
            entry("Erythrocyte count", "Male: 4.3–5.9 million/mm³", "4.3–5.9 × 10¹²/L"),
            cont("Female: 3.5–5.5 million/mm³", "3.5–5.5 × 10¹²/L"),
            entry("Erythrocyte sedimentation rate (Westergren)", "Male: 0–15 mm/h", "0–15 mm/h"),
            cont("Female: 0–20 mm/h", "0–20 mm/h"),
            entry("Hematocrit", "Male: 41%–53%", "0.41–0.53"),
            cont("Female: 36%–46%", "0.36–0.46"),
            entry("Hemoglobin, blood", "Male: 13.5–17.5 g/dL", "135–175 g/L"),
            cont("Female: 12.0–16.0 g/dL", "120–160 g/L"),
            entry("Hemoglobin A1c", "≤6%", "≤42 mmol/mol"),
            entry("Hemoglobin, plasma", "<4 mg/dL", "<0.62 mmol/L"),
            entry("Leukocyte count (WBC)", "4500–11,000/mm³", "4.5–11.0 × 10⁹/L"),
            entry("Neutrophils, segmented", "54%–62%", "0.54–0.62", indented = true),
            entry("Neutrophils, bands", "3%–5%", "0.03–0.05", indented = true),
            entry("Eosinophils", "1%–3%", "0.01–0.03", indented = true),
            entry("Basophils", "0%–0.75%", "0.00–0.0075", indented = true),
            entry("Lymphocytes", "25%–33%", "0.25–0.33", indented = true),
            entry("Monocytes", "3%–7%", "0.03–0.07", indented = true),
            entry("CD4⁺ T-lymphocyte count", ">500/mm³", ">0.5 × 10⁹/L"),
            entry("Platelet count", "150,000–400,000/mm³", "150–400 × 10⁹/L"),
            entry("Reticulocyte count", "0.5%–1.5%", "0.005–0.015"),
            entry("D-Dimer", "≤250 ng/mL", "≤1.4 nmol/L"),
            entry("Partial thromboplastin time (PTT) (activated)", "25–40 seconds", "25–40 seconds"),
            entry("Prothrombin time (PT)", "11–15 seconds", "11–15 seconds"),
            entry("Mean corpuscular hemoglobin (MCH)", "25–35 pg/cell", "0.39–0.54 fmol/cell"),
            entry(
                "Mean corpuscular hemoglobin concentration (MCHC)",
                "31%–36% Hb/cell",
                "4.8–5.6 mmol Hb/L",
            ),
            entry("Mean corpuscular volume (MCV)", "80–100 µm³", "80–100 fL"),
            LabTableRow.GroupHeader("Volume"),
            entry("Plasma", "Male: 25–43 mL/kg", "0.025–0.043 L/kg", indented = true),
            cont("Female: 28–45 mL/kg", "0.028–0.045 L/kg"),
            entry("Red cell", "Male: 20–36 mL/kg", "0.020–0.036 L/kg", indented = true),
            cont("Female: 19–31 mL/kg", "0.019–0.031 L/kg"),
        ),
    )

    private val URINE_SECTION = LabSection(
        title = "Urine",
        rows = listOf(
            entry("Calcium", "100–300 mg/24 h", "2.5–7.5 mmol/24 h"),
            entry("Creatinine clearance", "Male: 97–137 mL/min", "97–137 mL/min"),
            cont("Female: 88–128 mL/min", "88–128 mL/min"),
            entry("Osmolality", "50–1200 mOsmol/kg H₂O", "50–1200 mOsmol/kg H₂O"),
            entry("Oxalate", "8–40 µg/mL", "90–445 µmol/L"),
            entry("Proteins, total", "<150 mg/24 h", "<0.15 g/24 h"),
            entry("17-Hydroxycorticosteroids", "Male: 3.0–10.0 mg/24 h", "8.2–27.6 µmol/24 h"),
            cont("Female: 2.0–8.0 mg/24 h", "5.5–22.0 µmol/24 h"),
            entry("17-Ketosteroids, total", "Male: 8–20 mg/24 h", "28–70 µmol/24 h"),
            cont("Female: 6–15 mg/24 h", "21–52 µmol/24 h"),
        ),
    )

    private val BMI_SECTION = LabSection(
        title = "Body Mass Index (BMI)",
        siHeader = "SI Reference Intervals",
        rows = listOf(
            entry("Body Mass Index (BMI)", "Adult: 19–25 kg/m²", ""),
        ),
    )

    private val CSF_SECTION = LabSection(
        title = "Cerebrospinal Fluid",
        rows = listOf(
            entry("Cell count", "0–5/mm³", "0–5 × 10⁶/L"),
            entry("Chloride", "118–132 mEq/L", "118–132 mmol/L"),
            entry("Gamma globulin", "3%–12% total proteins", "0.03–0.12"),
            entry("Glucose", "40–70 mg/dL", "2.2–3.9 mmol/L"),
            entry("Pressure", "70–180 mm H₂O", "70–180 mm H₂O"),
            entry("Proteins, total", "<40 mg/dL", "<0.40 g/L"),
        ),
    )
}
