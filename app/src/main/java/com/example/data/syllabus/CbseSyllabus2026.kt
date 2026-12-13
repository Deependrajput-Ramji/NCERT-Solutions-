package com.example.data.syllabus

import androidx.compose.ui.graphics.Color
import com.example.data.model.ChapterItem
import com.example.data.model.SubjectItem
import com.example.data.model.TeamMember
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.PrismGold
import com.example.ui.theme.PrismGreen
import com.example.ui.theme.PrismOrange
import com.example.ui.theme.PrismRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SectionAirColor
import com.example.ui.theme.SectionSkyColor

/**
 * Official CBSE Class 9 Master Syllabus (Academic Session 2026–27 • NCF-SE 2023 Aligned Curriculum)
 * Transcribed directly from the uploaded CBSE Class 9 Master Syllabus 2026-27 PDF.
 */
object CbseSyllabus2026 {

    const val SESSION_LABEL = "CBSE Session 2026–27 • NCF-SE 2023 Aligned"

    val teamMembers: List<TeamMember> = listOf(
        TeamMember(1, "Atul Dubey", "Core Curriculum & Academics", PrismRed),
        TeamMember(2, "Lakshya Verma", "Content & Problem Curation", ElectricBlue),
        TeamMember(3, "Deependra Rajput", "Strategy & Student Operations", PrismGreen),
        TeamMember(4, "Suryansh Singh", "Design & Technical Support", PrismOrange)
    )

    val class9Subjects: List<SubjectItem> = listOf(
        SubjectItem(
            id = "math_041",
            code = "Code 041 / 241",
            name = "Mathematics (Standard / Basic)",
            shortName = "Mathematics",
            category = "Core Scholastic",
            marksSplit = "80 Theory + 20 Internal",
            accentColor = ElectricBlue,
            chapters = listOf(
                ChapterItem("m01", "Ch. 01", "The World of Numbers", "Unit I: Number Systems", "07 Marks", "Real numbers, irrational numbers on number line, decimal expansions, rationalization, laws of exponents."),
                ChapterItem("m02", "Ch. 02", "Linear Polynomials", "Unit II: Algebra", "20 Marks (Unit)", "Degree, zeros of a polynomial, remainder & factor theorems."),
                ChapterItem("m03", "Ch. 03", "Sequences & Progressions", "Unit II: Algebra", "20 Marks (Unit)", "Pattern recognition, general term, arithmetic sequences."),
                ChapterItem("m04", "Ch. 04", "Algebraic Identities", "Unit II: Algebra", "20 Marks (Unit)", "Standard quadratic & cubic identities, factorization of quadratic and cubic polynomials."),
                ChapterItem("m05", "Ch. 05", "Linear Equations in Two Variables", "Unit II: Algebra", "20 Marks (Unit)", "Standard form ax + by + c = 0, infinite solutions, graphical representation."),
                ChapterItem("m06", "Ch. 06", "Orienting Yourself: The Use of Coordinates", "Unit III: Coordinate Geometry", "04 Marks", "Cartesian plane, abscissa, ordinate, coordinates of a point, plotting in four quadrants."),
                ChapterItem("m07", "Ch. 07", "Introduction to Euclid's Geometry", "Unit IV: Geometry", "25 Marks (Unit)", "Definitions, Euclid's 7 axioms, 5 postulates, and geometric proofs."),
                ChapterItem("m08", "Ch. 08", "Lines and Angles", "Unit IV: Geometry", "25 Marks (Unit)", "Linear pair, vertically opposite angles, parallel lines, transversals, angle sum properties."),
                ChapterItem("m09", "Ch. 09", "Triangles", "Unit IV: Geometry", "25 Marks (Unit)", "Criteria for congruence (SAS, ASA, AAS, SSS, RHS), isosceles properties & inequalities."),
                ChapterItem("m10", "Ch. 10", "Quadrilaterals", "Unit IV: Geometry", "25 Marks (Unit)", "Properties of parallelogram, rhombus, rectangle, and Mid-Point Theorem."),
                ChapterItem("m11", "Ch. 11", "Circles", "Unit IV: Geometry", "25 Marks (Unit)", "Equal chords, angle subtended by an arc at center, cyclic quadrilaterals."),
                ChapterItem("m12", "Ch. 12", "Area and Perimeter", "Unit V: Mensuration", "14 Marks (Unit)", "Semiperimeter & Heron's formula for area of triangles and applications."),
                ChapterItem("m13", "Ch. 13", "Surface Areas and Volumes", "Unit V: Mensuration", "14 Marks (Unit)", "CSA, TSA & Volume of right circular cones, spheres, and hemispheres."),
                ChapterItem("m14", "Ch. 14", "Introduction to Probability", "Unit VI: Statistics & Probability", "10 Marks (Unit)", "Experimental (empirical) and theoretical probability."),
                ChapterItem("m15", "Ch. 15", "Statistics", "Unit VI: Statistics & Probability", "10 Marks (Unit)", "Bar graphs, histograms (varying base lengths), frequency polygons.")
            )
        ),
        SubjectItem(
            id = "sci_086",
            code = "Code 086",
            name = "Science Integrated",
            shortName = "Science",
            category = "Core Scholastic",
            marksSplit = "80 Theory + 20 Internal",
            accentColor = PrismGreen,
            chapters = listOf(
                ChapterItem("s01", "Ch. 01", "Exploring Mixtures & Separation", "Unit I: Matter (Chemistry)", "25 Marks (Unit)", "Pure substances, mixtures, solutions, suspensions, colloids, separation techniques, physical & chemical changes."),
                ChapterItem("s02", "Ch. 02", "Journey Inside the Atom", "Unit I: Matter (Chemistry)", "25 Marks (Unit)", "Subatomic particles (electron, proton, neutron), Thomson, Rutherford & Bohr models, valency, isotopes, isobars."),
                ChapterItem("s03", "Ch. 03", "Atomic Foundations of Matter", "Unit I: Matter (Chemistry)", "25 Marks (Unit)", "Laws of chemical combination, Dalton's atomic theory, atoms, molecules, atomicity, chemical formulae, molecular mass."),
                ChapterItem("s04", "Ch. 04", "Exploration in Secondary Science", "Unit II: Living World (Biology)", "22 Marks (Unit)", "Scientific method, inquiry-based learning, biological & laboratory observation."),
                ChapterItem("s05", "Ch. 05", "Cell: Building Blocks of Life", "Unit II: Living World (Biology)", "22 Marks (Unit)", "Cell theory, prokaryotic vs eukaryotic cells, plasma membrane, nucleus, cytoplasm, cell organelles."),
                ChapterItem("s06", "Ch. 06", "Tissues in Action", "Unit II: Living World (Biology)", "22 Marks (Unit)", "Meristematic & permanent plant tissues; epithelial, connective, muscular & nervous animal tissues."),
                ChapterItem("s07", "Ch. 07", "Reproduction", "Unit II: Living World (Biology)", "22 Marks (Unit)", "Asexual & sexual modes of reproduction in organisms, life cycles & continuity of life."),
                ChapterItem("s08", "Ch. 08", "Patterns in Life", "Unit II: Living World (Biology)", "22 Marks (Unit)", "Biological diversity, classification hierarchy & systems, evolutionary adaptation."),
                ChapterItem("s09", "Ch. 09", "Describing Motion Around Us", "Unit III: Physics", "27 Marks (Unit)", "Distance, displacement, speed, velocity, acceleration, distance-time & velocity-time graphs, equations of motion."),
                ChapterItem("s10", "Ch. 10", "How Forces Affect Motion", "Unit III: Physics", "27 Marks (Unit)", "Newton's three laws, inertia, momentum, universal law of gravitation, free fall, mass vs weight, buoyancy."),
                ChapterItem("s11", "Ch. 11", "Work, Energy & Simple Machines", "Unit III: Physics", "27 Marks (Unit)", "Mechanical work done by force, kinetic & potential energy, conservation of energy, power, levers & simple machines."),
                ChapterItem("s12", "Ch. 12", "Sound Waves", "Unit III: Physics", "27 Marks (Unit)", "Production & propagation of sound, longitudinal waves, frequency, amplitude, reflection, echo, SONAR & ultrasound."),
                ChapterItem("s13", "Ch. 13", "Earth as a System (Energy, Matter & Life)", "Unit IV: Earth & Environment", "06 Marks", "Biogeochemical cycles, energy flow, interdependence of biosphere, atmosphere, hydrosphere & lithosphere, sustainability.")
            )
        ),
        SubjectItem(
            id = "eng_184",
            code = "Code 184",
            name = "English Language & Literature (Kaveri)",
            shortName = "English",
            category = "Language 1 (R1)",
            marksSplit = "80 Theory + 20 ASL/Portfolio",
            accentColor = PrismOrange,
            chapters = listOf(
                ChapterItem("e01", "Unit 1", "How I Taught My Grandmother to Read", "Section C: Kaveri Literature", "30 Marks (Sec C)", "Prose & Theme Module • Summary, word meanings, Q&A solutions."),
                ChapterItem("e02", "Unit 2", "The Pot Maker", "Section C: Kaveri Literature", "30 Marks (Sec C)", "Prose & Craftsmanship • Character sketch, extract-based questions."),
                ChapterItem("e03", "Unit 3", "Winds of Change", "Section C: Kaveri Literature", "30 Marks (Sec C)", "Prose & Poetry • Literary devices, RTC, NCERT solutions."),
                ChapterItem("e04", "Unit 4", "Vitamin-M", "Section C: Kaveri Literature", "30 Marks (Sec C)", "Prose & Values • Theme analysis, short & long answer notes."),
                ChapterItem("e05", "Unit 5", "The World of Limitless Possibilities", "Section C: Kaveri Literature", "30 Marks (Sec C)", "Prose & Innovation • Comprehension notes, competency questions."),
                ChapterItem("e06", "Unit 6", "Twin Melodies", "Section C: Kaveri Literature", "30 Marks (Sec C)", "Poetry & Aesthetics • Stanza-wise explanation, poetic devices."),
                ChapterItem("e07", "Unit 7", "Carrier of Words", "Section C: Kaveri Literature", "30 Marks (Sec C)", "Prose & Communication • Vocabulary bank, textbook exercises."),
                ChapterItem("e08", "Unit 8", "Follow That Dream", "Section C: Kaveri Literature", "30 Marks (Sec C)", "Poetry & Inspiration • Central idea, paraphrase & solutions."),
                ChapterItem("e09", "Sec. A", "Reading Comprehension Skills", "Section A: Reading Skills", "20 Marks", "Discursive Passage (400–450 words) & Case-Based Factual Passage (200–250 words) with visual/chart interpretation."),
                ChapterItem("e10", "Sec. B", "Grammar & Creative Writing", "Section B: Grammar & Writing", "30 Marks", "Tenses, Modals, Concord, Reported Speech, Determiners, Type-1 Conditionals, Clauses; Notice, Formal Letter/Email, Speech/Article, Essay.")
            )
        ),
        SubjectItem(
            id = "sst_087",
            code = "Code 087",
            name = "Social Science",
            shortName = "Social Sci.",
            category = "Core Scholastic",
            marksSplit = "80 Theory + 20 Project",
            accentColor = PrismRed,
            chapters = listOf(
                ChapterItem("sst_h1", "History Ch. 1", "The French Revolution", "I. History (India & Contemporary World – I)", "20 Marks (Hist.)", "Old Regime, 1789 outbreak, abolition of monarchy, Reign of Terror."),
                ChapterItem("sst_h2", "History Ch. 2", "Socialism in Europe and the Russian Revolution", "I. History (India & Contemporary World – I)", "20 Marks (Hist.)", "1905 & 1917 revolutions, Bolsheviks, Stalinism."),
                ChapterItem("sst_h3", "History Ch. 3", "Nazism and the Rise of Hitler", "I. History (India & Contemporary World – I)", "20 Marks (Hist.)", "Weimar Republic, Hitler's rise, Nazi worldview & youth."),
                ChapterItem("sst_h4", "History Ch. 4", "India's Past: Forest Society, Pastoralism & Cultural Transformations", "I. History (India & Contemporary World – I)", "20 Marks (Hist.)", "Colonial forestry, tribal rebellions & pastoral nomads."),
                ChapterItem("sst_g1", "Geo. Ch. 1", "India — Size and Location", "II. Geography (Contemporary India – I)", "20 Marks (Geo.)", "Latitudes, longitudes, Standard Meridian, India's neighbours."),
                ChapterItem("sst_g2", "Geo. Ch. 2", "Physical Features of India", "II. Geography (Contemporary India – I)", "20 Marks (Geo.)", "Himalayas, Northern Plains, Peninsular Plateau, Deserts, Coastal Plains, Islands & Map Work."),
                ChapterItem("sst_g3", "Geo. Ch. 3", "Drainage", "II. Geography (Contemporary India – I)", "20 Marks (Geo.)", "Indus, Ganga, Brahmaputra & Peninsular river systems, lakes."),
                ChapterItem("sst_g4", "Geo. Ch. 4", "Climate", "II. Geography (Contemporary India – I)", "20 Marks (Geo.)", "Climatic controls, Indian monsoon mechanism, advancing & retreating seasons, rainfall."),
                ChapterItem("sst_g5", "Geo. Ch. 5", "Natural Vegetation and Wildlife", "II. Geography (Contemporary India – I)", "20 Marks (Geo.)", "Forest types, flora-fauna conservation."),
                ChapterItem("sst_g6", "Geo. Ch. 6", "Population", "II. Geography (Contemporary India – I)", "20 Marks (Geo.)", "Size, distribution, density, growth & occupational structure."),
                ChapterItem("sst_p1", "Pol.Sci Ch. 1", "What is Democracy? Why Democracy?", "III. Political Science (Democratic Politics – I)", "20 Marks (Pol.)", "Features of democracy & arguments for and against democracy."),
                ChapterItem("sst_p2", "Pol.Sci Ch. 2", "Constitutional Design", "III. Political Science (Democratic Politics – I)", "20 Marks (Pol.)", "Apartheid in South Africa, Constituent Assembly, Indian Preamble."),
                ChapterItem("sst_p3", "Pol.Sci Ch. 3", "Electoral Politics", "III. Political Science (Democratic Politics – I)", "20 Marks (Pol.)", "Constituencies, voter list, nomination, Election Commission of India."),
                ChapterItem("sst_p4", "Pol.Sci Ch. 4", "Working of Institutions", "III. Political Science (Democratic Politics – I)", "20 Marks (Pol.)", "Parliament, Prime Minister & Council of Ministers, Judiciary."),
                ChapterItem("sst_p5", "Pol.Sci Ch. 5", "Democratic Rights", "III. Political Science (Democratic Politics – I)", "20 Marks (Pol.)", "Six Fundamental Rights under the Indian Constitution."),
                ChapterItem("sst_e1", "Eco. Ch. 1", "The Story of Village Palampur", "IV. Economics", "20 Marks (Eco.)", "Factors of production: land, labour, physical & human capital."),
                ChapterItem("sst_e2", "Eco. Ch. 2", "People as a Resource", "IV. Economics", "20 Marks (Eco.)", "Human capital, economic activities, education, health & unemployment."),
                ChapterItem("sst_e3", "Eco. Ch. 3", "Poverty as a Challenge", "IV. Economics", "20 Marks (Eco.)", "Poverty line, vulnerable groups, causes, anti-poverty measures, global & Indian trends."),
                ChapterItem("sst_e4", "Eco. Ch. 4", "Food Security in India", "IV. Economics", "20 Marks (Eco.)", "FCI Buffer Stock, Minimum Support Price (MSP), Public Distribution System (PDS).")
            )
        ),
        SubjectItem(
            id = "hin_a_002",
            code = "Code 002",
            name = "Hindi Course A (Kshitij & Kritika)",
            shortName = "Hindi A",
            category = "Language 2/3",
            marksSplit = "80 Theory + 20 Internal",
            accentColor = PrismGold,
            chapters = listOf(
                ChapterItem("ha01", "Gadya 1", "Do Bailon Ki Katha", "Kshitij Part 1 (Gadya Khand)", "30 Marks (Lit.)", "Premchand • Katha saransh, prashn-uttar & ashay."),
                ChapterItem("ha02", "Gadya 2", "Lhasa Ki Aur", "Kshitij Part 1 (Gadya Khand)", "30 Marks (Lit.)", "Rahul Sankrityayan • Yatra vrittant, Q&A & shabdarth."),
                ChapterItem("ha03", "Gadya 3", "Upbhoktavad Ki Sanskriti", "Kshitij Part 1 (Gadya Khand)", "30 Marks (Lit.)", "Shyamacharan Dubey • Nibandh vishleshan & solutions."),
                ChapterItem("ha04", "Gadya 4", "Sanwale Sapnon Ki Yaad", "Kshitij Part 1 (Gadya Khand)", "30 Marks (Lit.)", "Jabir Husain • Salim Ali sansmaran & NCERT Q&A."),
                ChapterItem("ha05", "Gadya 5", "Premchand Ke Phate Joote", "Kshitij Part 1 (Gadya Khand)", "30 Marks (Lit.)", "Harishankar Parsai • Vyangya vyakhya & exercises."),
                ChapterItem("ha06", "Gadya 6", "Mere Bachpan Ke Din", "Kshitij Part 1 (Gadya Khand)", "30 Marks (Lit.)", "Mahadevi Verma • Sansmaran notes & Q&A."),
                ChapterItem("ha07", "Kavya 7", "Sakhiyan evam Sabad (Kabir)", "Kshitij Part 1 (Kavya Khand)", "30 Marks (Lit.)", "Kabir ke dohe, bhavarth, kavyagat visheshta."),
                ChapterItem("ha08", "Kavya 8", "Vaakh (Laldyad)", "Kshitij Part 1 (Kavya Khand)", "30 Marks (Lit.)", "Kashmiri kavayitri Laldyad • Bhavarth & NCERT solutions."),
                ChapterItem("ha09", "Kavya 9", "Savaiye (Raskhan)", "Kshitij Part 1 (Kavya Khand)", "30 Marks (Lit.)", "Raskhan Krishna bhakti • Pada vyakhya & prashn-uttar."),
                ChapterItem("ha10", "Kavya 10", "Kaidi aur Kokila", "Kshitij Part 1 (Kavya Khand)", "30 Marks (Lit.)", "Makhanlal Chaturvedi • Swatantrata sangram kavita & notes."),
                ChapterItem("ha11", "Kavya 11", "Gram Shree", "Kshitij Part 1 (Kavya Khand)", "30 Marks (Lit.)", "Sumitranandan Pant • Prakriti chitran & NCERT Q&A."),
                ChapterItem("ha12", "Kavya 12", "Megh Aaye", "Kshitij Part 1 (Kavya Khand)", "30 Marks (Lit.)", "Sarveshwar Dayal Saxena • Manvikaran alankar & bhavarth."),
                ChapterItem("ha13", "Kavya 13", "Bachche Kaam Par Ja Rahe Hain", "Kshitij Part 1 (Kavya Khand)", "30 Marks (Lit.)", "Rajesh Joshi • Bal shram samvedna & solutions."),
                ChapterItem("ha14", "Kritika 1", "Is Jal Pralay Mein", "Kritika Part 1", "30 Marks (Lit.)", "Phanishwar Nath Renu • Patna badh reportaj."),
                ChapterItem("ha15", "Kritika 2", "Mere Sang Ki Auratein", "Kritika Part 1", "30 Marks (Lit.)", "Mridula Garg • Parivarik sansmaran & character analysis."),
                ChapterItem("ha16", "Kritika 3", "Reedh Ki Haddi", "Kritika Part 1", "30 Marks (Lit.)", "Jagdishchandra Mathur • Ekanki samiksha & Q&A.")
            )
        ),
        SubjectItem(
            id = "hin_b_085",
            code = "Code 085",
            name = "Hindi Course B (Sparsh & Sanchayan)",
            shortName = "Hindi B",
            category = "Language 2/3",
            marksSplit = "80 Theory + 20 Internal",
            accentColor = Color(0xFFD97706),
            chapters = listOf(
                ChapterItem("hb01", "Sparsh 1", "Dukh Ka Adhikar", "Sparsh Part 1 (Gadya Khand)", "30 Marks (Lit.)", "Yashpal • Samajik varg bhed, saransh & Q&A."),
                ChapterItem("hb02", "Sparsh 2", "Everest: Meri Shikhar Yatra", "Sparsh Part 1 (Gadya Khand)", "30 Marks (Lit.)", "Bachendri Pal • Sahasik yatra & NCERT solutions."),
                ChapterItem("hb03", "Sparsh 3", "Tum Kab Jaoge, Atithi", "Sparsh Part 1 (Gadya Khand)", "30 Marks (Lit.)", "Sharad Joshi • Hasya-vyangya & textbook Q&A."),
                ChapterItem("hb04", "Sparsh 4", "Vaigyanik Chetna Ke Vahak: C.V. Raman", "Sparsh Part 1 (Gadya Khand)", "30 Marks (Lit.)", "Dheeranjan Malve • Raman Effect & jeevan parichay."),
                ChapterItem("hb05", "Sparsh 5", "Shukratare Ke Saman", "Sparsh Part 1 (Gadya Khand)", "30 Marks (Lit.)", "Swami Anand • Mahadev Desai sansmaran & Q&A."),
                ChapterItem("hb06", "Sparsh 6", "Pad (Raidas)", "Sparsh Part 1 (Kavya Khand)", "30 Marks (Lit.)", "Sant Raidas • Bhakti bhav & vyakhya."),
                ChapterItem("hb07", "Sparsh 7", "Dohe (Rahim)", "Sparsh Part 1 (Kavya Khand)", "30 Marks (Lit.)", "Rahim ke neeti dohe • Bhavarth & exercises."),
                ChapterItem("hb08", "Sparsh 8", "Geet-Ageet", "Sparsh Part 1 (Kavya Khand)", "30 Marks (Lit.)", "Ramdhari Singh Dinkar • Kavya saundarya & Q&A."),
                ChapterItem("hb09", "Sparsh 9", "Agnipath", "Sparsh Part 1 (Kavya Khand)", "30 Marks (Lit.)", "Harivansh Rai Bachchan • Prerna kavita & notes."),
                ChapterItem("hb10", "Sparsh 10", "Naye Ilake Mein / Khushboo Rachte Hain Haath", "Sparsh Part 1 (Kavya Khand)", "30 Marks (Lit.)", "Arun Kamal • Samajik yatharth & solutions."),
                ChapterItem("hb11", "Sanchayan 1", "Gillu", "Sanchayan Part 1", "30 Marks (Lit.)", "Mahadevi Verma • Rekha-chitra & NCERT Q&A."),
                ChapterItem("hb12", "Sanchayan 2", "Smriti", "Sanchayan Part 1", "30 Marks (Lit.)", "Shriram Sharma • Bachpan ki ghatna & solutions."),
                ChapterItem("hb13", "Sanchayan 3", "Kallu Kumhar Ki Unakoti", "Sanchayan Part 1", "30 Marks (Lit.)", "K. Vikram Singh • Tripura yatra vrittant."),
                ChapterItem("hb14", "Sanchayan 4", "Mera Chhota-Sa Niji Pustakalaya", "Sanchayan Part 1", "30 Marks (Lit.)", "Dharmveer Bharati • Pustak prem & exercises.")
            )
        ),
        SubjectItem(
            id = "ai_417",
            code = "Code 417",
            name = "Artificial Intelligence",
            shortName = "AI (417)",
            category = "Skill Subject (6th)",
            marksSplit = "50 Theory + 50 Practical",
            accentColor = SectionSkyColor,
            chapters = listOf(
                ChapterItem("ai_a1", "Part A • Ch. 1", "Communication Skills-I", "Part A: Employability Skills", "10 Marks (Part A)", "Verbal, non-verbal, visual communication & writing skills."),
                ChapterItem("ai_a2", "Part A • Ch. 2", "Self-Management Skills-I", "Part A: Employability Skills", "10 Marks (Part A)", "Self-confidence, strengths, weaknesses & positive thinking."),
                ChapterItem("ai_a3", "Part A • Ch. 3", "ICT Skills-I", "Part A: Employability Skills", "10 Marks (Part A)", "Computer basics, internet, email & digital safety."),
                ChapterItem("ai_a4", "Part A • Ch. 4", "Entrepreneurial Skills-I", "Part A: Employability Skills", "10 Marks (Part A)", "Types of businesses & entrepreneurship development."),
                ChapterItem("ai_a5", "Part A • Ch. 5", "Green Skills-I", "Part A: Employability Skills", "10 Marks (Part A)", "Sustainable development, environment & green economy."),
                ChapterItem("ai_b1", "Part B • Ch. 1", "AI Reflection, Project Cycle and Ethics", "Part B: Subject Specific", "40 Marks (Part B)", "AI domains (Data, CV, NLP), 4Ws canvas, AI project cycle & ethical frameworks."),
                ChapterItem("ai_b2", "Part B • Ch. 2", "Data Literacy", "Part B: Subject Specific", "40 Marks (Part B)", "Data privacy, security, acquisition, processing & interpretation."),
                ChapterItem("ai_b3", "Part B • Ch. 3", "Math for AI (Statistics & Probability)", "Part B: Subject Specific", "40 Marks (Part B)", "Patterns, statistics, probability & real-life AI applications."),
                ChapterItem("ai_b4", "Part B • Ch. 4", "Introduction to Generative AI", "Part B: Subject Specific", "40 Marks (Part B)", "Supervised vs Generative AI, GANs, LLMs, benefits & ethical concerns."),
                ChapterItem("ai_b5", "Part B • Ch. 5", "Introduction to Python", "Part B: Subject Specific", "40 Marks (Part B)", "Variables, data types, input/output, conditionals, loops & lists in Python.")
            )
        ),
        SubjectItem(
            id = "it_402",
            code = "Code 402",
            name = "Information Technology",
            shortName = "IT (402)",
            category = "Skill Subject (6th)",
            marksSplit = "50 Theory + 50 Practical",
            accentColor = SectionAirColor,
            chapters = listOf(
                ChapterItem("it_a", "Part A", "Employability Skills-I (Ch. 1–5)", "Part A: Employability Skills", "10 Marks", "Communication, Self-Management, Basic ICT, Entrepreneurial & Green Skills."),
                ChapterItem("it_b1", "Part B • Ch. 1", "Introduction to IT–ITeS Industry", "Part B: Subject Specific", "40 Marks (Part B)", "BPO, BPM, MNCs, IT applications in education, banking & healthcare."),
                ChapterItem("it_b2", "Part B • Ch. 2", "Data Entry & Keyboarding Skills", "Part B: Subject Specific", "40 Marks (Part B)", "Touch typing, home keys, RapidTyping, typing speed & accuracy."),
                ChapterItem("it_b3", "Part B • Ch. 3", "Digital Documentation", "Part B: Subject Specific", "40 Marks (Part B)", "LibreOffice Writer formatting, tables, mail merge & print preview."),
                ChapterItem("it_b4", "Part B • Ch. 4", "Electronic Spreadsheet", "Part B: Subject Specific", "40 Marks (Part B)", "LibreOffice Calc formulas, functions, cell referencing & charts."),
                ChapterItem("it_b5", "Part B • Ch. 5", "Digital Presentation", "Part B: Subject Specific", "40 Marks (Part B)", "LibreOffice Impress slide layouts, master slides, animations & transitions.")
            )
        ),
        SubjectItem(
            id = "ca_165",
            code = "Code 165",
            name = "Computer Applications",
            shortName = "Comp. App.",
            category = "Skill Subject (6th)",
            marksSplit = "50 Theory + 50 Practical",
            accentColor = DeepNavy,
            chapters = listOf(
                ChapterItem("ca01", "Ch. 1", "Computer Systems & Architecture", "Unit 1: Basics of IT", "50 Theory", "CPU, ALU, CU, primary & secondary memory, storage devices & I/O."),
                ChapterItem("ca02", "Ch. 2", "Types of Software & Operating Systems", "Unit 1: Basics of IT", "50 Theory", "System vs application software, OS functions, device drivers & utilities."),
                ChapterItem("ca03", "Ch. 3", "Computer Networking & Cloud Computing", "Unit 1: Basics of IT", "50 Theory", "LAN/MAN/WAN, wired & wireless media, cloud computing basics."),
                ChapterItem("ca04", "Ch. 4", "Cyber-Safety & Digital Ethics", "Unit 2: Cyber-Safety", "50 Theory", "Safe browsing, identity protection, confidentiality, malware & cybercrime."),
                ChapterItem("ca05", "Ch. 5", "Word Processing (Writer/Word)", "Unit 3: Office Tools", "50 Theory", "Document creation, headers/footers, tables, symbols & formatting."),
                ChapterItem("ca06", "Ch. 6", "Presentation Tools (Impress/PowerPoint)", "Unit 3: Office Tools", "50 Theory", "Slide design, multimedia insertion, slide show & custom animations."),
                ChapterItem("ca07", "Ch. 7", "Spreadsheets (Calc/Excel)", "Unit 3: Office Tools", "50 Theory", "Formulas, SUM/AVERAGE/MAX/MIN/IF functions, relative/absolute referencing & charts.")
            )
        )
    )

    fun findSubjectById(id: String): SubjectItem =
        class9Subjects.firstOrNull { it.id == id } ?: class9Subjects.first()

    fun findChapter(subjectId: String, chapterId: String): Pair<SubjectItem, ChapterItem> {
        val subject = findSubjectById(subjectId)
        val chapter = subject.chapters.firstOrNull { it.id == chapterId } ?: subject.chapters.first()
        return subject to chapter
    }
}
