package com.placement.dsa.ai;

import com.placement.dsa.dto.*;
import com.placement.dsa.entity.AcademicPaper;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.MockInterview;
import com.placement.dsa.entity.MockInterviewQuestion;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DemoProvider implements AIProvider {

    @Override
    public String getProviderName() {
        return "Built-in AI Algorithmic & Educational Engine (Demo Mode)";
    }

    @Override
    public PaperResponseDto generatePaper(PaperGenerationDto request) {
        int count = request.getQuestionCount() != null ? request.getQuestionCount() : 10;
        int totalMarks = request.getTotalMarks() != null ? request.getTotalMarks() : 50;
        int duration = request.getDurationMinutes() != null ? request.getDurationMinutes() : 60;
        String subject = (request.getSubject() != null && !request.getSubject().isBlank()) ? request.getSubject().trim() : "Data Structures";
        String topic = (request.getTopic() != null && !request.getTopic().isBlank()) ? request.getTopic().trim() : "Binary Search Trees";
        String level = request.getAcademicLevel() != null ? request.getAcademicLevel() : "Undergraduate";
        String difficulty = request.getDifficulty() != null ? request.getDifficulty() : "Medium";
        String citationStyle = request.getCitationStyle() != null ? request.getCitationStyle() : "IEEE";
        String language = request.getLanguage() != null ? request.getLanguage() : "English";

        // 1. Build Full Structured Academic Research Paper
        String academicTitle = buildAcademicTitle(subject, topic, difficulty);
        String abstractText = buildAcademicAbstract(subject, topic, level, difficulty, language);
        List<String> keywords = buildAcademicKeywords(subject, topic, difficulty);
        String introduction = buildAcademicIntroduction(subject, topic, level, difficulty, language);
        List<PaperSectionDto> sections = buildAcademicSections(subject, topic, level, difficulty, language);
        String discussion = buildAcademicDiscussion(subject, topic, level, difficulty, language);
        String conclusion = buildAcademicConclusion(subject, topic, level, difficulty, language);
        List<PaperReferenceDto> referenceItems = buildStructuredReferences(subject, topic, citationStyle);

        // 2. Build Citations & References String
        List<String> citations = new ArrayList<>();
        for (PaperReferenceDto ref : referenceItems) {
            citations.add(ref.getCitationText());
        }
        if (citations.isEmpty() && !"None".equalsIgnoreCase(citationStyle)) {
            citations.add("[1] Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C. (2022). Introduction to Algorithms (4th ed.). MIT Press.");
            citations.add("[2] Silberschatz, A., Korth, H. F., & Sudarshan, S. (2020). Database System Concepts (7th ed.). McGraw-Hill.");
            citations.add("[3] Tanenbaum, A. S., & Wetherall, D. J. (2021). Computer Networks (6th ed.). Pearson.");
        }

        // 3. Build Academic Evaluation & Practice Questions (Appendix)
        List<PaperQuestionDto> questions = new ArrayList<>();
        int mcqCount = Math.max(1, count * 4 / 10); // 40% MCQs
        int shortCount = Math.max(1, count * 3 / 10); // 30% Short Answer
        int codingCount = Math.max(1, count - mcqCount - shortCount); // 30% Coding / Analytical

        int mcqMarks = 2;
        int shortMarks = 5;
        int codingMarks = 10;

        int calculatedTotal = (mcqCount * mcqMarks) + (shortCount * shortMarks) + (codingCount * codingMarks);
        if (calculatedTotal != totalMarks && calculatedTotal > 0) {
            double scale = (double) totalMarks / calculatedTotal;
            mcqMarks = Math.max(1, (int) Math.round(mcqMarks * scale));
            shortMarks = Math.max(2, (int) Math.round(shortMarks * scale));
            codingMarks = Math.max(4, (int) Math.round(codingMarks * scale));
        }

        int qIndex = 1;
        for (int i = 1; i <= mcqCount; i++) {
            questions.add(buildTopicSpecificMCQ(qIndex++, i, subject, topic, difficulty, language, mcqMarks));
        }
        for (int i = 1; i <= shortCount; i++) {
            questions.add(buildTopicSpecificShortAnswer(qIndex++, i, subject, topic, difficulty, language, shortMarks));
        }
        for (int i = 1; i <= codingCount; i++) {
            questions.add(buildTopicSpecificCodingQuestion(qIndex++, i, subject, topic, difficulty, language, codingMarks));
        }

        String instructions = "1. Read all questions carefully.\n2. Provide structured responses citing theoretical invariants.\n3. State explicit asymptotic time and auxiliary space bounds.";
        if ("Hindi".equalsIgnoreCase(language) || "हिंदी".equalsIgnoreCase(language)) {
            instructions = "1. परीक्षा पत्र के सभी प्रश्नों को ध्यान से पढ़ें।\n2. आवश्यक प्रमाण और सैद्धांतिक अवधारणाओं को स्पष्ट करें।\n3. टाइम और स्पेस कॉम्प्लेक्सिटी का स्पष्ट उल्लेख करें।";
        } else if ("Gujarati".equalsIgnoreCase(language) || "ગુજરાતી".equalsIgnoreCase(language)) {
            instructions = "1. પરીક્ષા પત્રના તમામ પ્રશ્નો ધ્યાનપૂર્વક વાંચો.\n2. સૈદ્ધાંતિક નિયમો અને અલ્ગોરિધમિક તર્કના આધારે જવાબો આપો.\n3. ટાઈમ અને સ્પેસ કોમ્પ્લેક્સિટી સ્પષ્ટપણે દર્શાવો.";
        }

        int estimatedWords = 450 + (sections.size() * 320) + 200 + 150;

        return PaperResponseDto.builder()
                .title(academicTitle)
                .institutionName(request.getInstitutionName() != null ? request.getInstitutionName() : "DEPARTMENT OF COMPUTER SCIENCE & ENGINEERING")
                .subject(subject)
                .topic(topic)
                .academicLevel(level)
                .difficulty(difficulty)
                .paperType(request.getPaperType() != null ? request.getPaperType() : "Academic Examination Paper")
                .abstractText(abstractText)
                .keywords(keywords)
                .introduction(introduction)
                .sections(sections)
                .discussion(discussion)
                .conclusion(conclusion)
                .language(language)
                .wordCount(estimatedWords)
                .validationStatus("VALIDATED")
                .referenceItems(referenceItems)
                .questionCount(questions.size())
                .totalMarks(totalMarks)
                .durationMinutes(duration)
                .citationStyle(citationStyle)
                .instructions(instructions)
                .referencesText(String.join("\n", citations))
                .answerKeyGenerated(true)
                .createdAt(LocalDateTime.now())
                .fallbackMode(true)
                .questions(questions)
                .citations(citations)
                .build();
    }

    // ==========================================
    // STRUCTURED ACADEMIC RESEARCH PAPER BUILDERS
    // ==========================================

    private String buildAcademicTitle(String subject, String topic, String difficulty) {
        com.placement.dsa.entity.DifficultyLevel diff = com.placement.dsa.entity.DifficultyLevel.from(difficulty);
        if (diff == com.placement.dsa.entity.DifficultyLevel.EASY) {
            return String.format("Foundational Principles of %s: Structural Invariants, Core Mechanics, and Educational Perspectives", topic);
        } else if (diff == com.placement.dsa.entity.DifficultyLevel.HARD) {
            return String.format("Advanced Algorithmic Frontiers in %s: Asymptotic Lower Bounds, Amortized Guarantees, and Concurrency Invariants", topic);
        } else {
            return String.format("A Comprehensive Study on %s in %s: Structural Invariants, Algorithmic Analysis, and Computational Trade-offs", topic, subject);
        }
    }

    private String buildAcademicAbstract(String subject, String topic, String level, String difficulty, String language) {
        boolean isHindi = "Hindi".equalsIgnoreCase(language) || "हिंदी".equalsIgnoreCase(language);
        boolean isGujarati = "Gujarati".equalsIgnoreCase(language) || "ગુજરાતી".equalsIgnoreCase(language);
        com.placement.dsa.entity.DifficultyLevel diff = com.placement.dsa.entity.DifficultyLevel.from(difficulty);

        if (isHindi) {
            return String.format("यह शोध पत्र %s (%s) के सैद्धांतिक आधार, एल्गोरिद्मिक जटिलता और व्यावहारिक अनुप्रयोगों का एक व्यापक और व्यवस्थित अध्ययन प्रस्तुत करता है। %s स्तर के विद्यार्थियों के लिए डिज़ाइन किए गए इस पत्र में %s स्तर की विश्लेषणात्मक गहराई के साथ संरचनात्मक नियमों, टाइम-स्पेस ट्रेड-ऑफ और महत्वपूर्ण सीमाओं का विस्तृत अन्वेषण किया गया है। निष्कर्ष आधुनिक कंप्यूटिंग प्रणालियों में इसके प्रभावी कार्यान्वयन के लिए ठोस दिशानिर्देश प्रदान करते हैं।",
                    topic, subject, level, difficulty);
        } else if (isGujarati) {
            return String.format("આ સંશોધન પત્ર %s (%s) ના સૈદ્ધાંતિક આધાર, અલ્ગોરિધમિક જટિલતા અને વ્યવહારુ ઉપયોગોનો એક વિસ્તૃત અને પદ્ધતિસરનો અભ્યાસ રજૂ કરે છે. %s સ્તરના અભ્યાસક્રમ અનુસાર %s મુશ્કેલી સ્તર સાથે સંરચનાત્મક નિયમો, ટાઈમ-સ્પેસ ટ્રેડ-ઓફ અને સીમાવર્તી પરિસ્થિતિઓનું વિશ્લેષણ કરવામાં આવ્યું છે.",
                    topic, subject, level, difficulty);
        }

        if (diff == com.placement.dsa.entity.DifficultyLevel.EASY) {
            return String.format("This paper provides an accessible and structured exposition of %s within the scope of %s. Geared toward %s learners, the study delineates the foundational architectural properties, operational mechanisms, and essential boundary conditions that govern the topic. Through concrete step-by-step walkthroughs, elementary complexity bounds are established, proving constant and linear guarantees where applicable. The work bridges theoretical definitions with introductory software engineering principles.",
                    topic, subject, level);
        } else if (diff == com.placement.dsa.entity.DifficultyLevel.HARD) {
            return String.format("This paper presents a rigorous theoretical and empirical investigation into %s in the context of %s. We establish mathematical invariants under adversarial inputs, analyze amortized complexity using potential function formulations, and examine memory hierarchy interactions including cache locality and concurrent synchronization primitives. Targeted at advanced %s scholarship, our findings demonstrate how optimal structural adaptations minimize constant factors and eliminate worst-case asymptotic bottlenecks in latency-critical distributed infrastructures.",
                    topic, subject, level);
        } else {
            return String.format("This academic research paper conducts an in-depth investigation into %s within the domain of %s. Tailored for %s academic study at a %s difficulty level, we formally model core structural properties, evaluate traversal and state-transition algorithms, and derive exact time and auxiliary space asymptotic bounds. Furthermore, we examine empirical performance across modern computer systems, providing a comparative synthesis against alternative computational paradigms to guide optimal systems design.",
                    topic, subject, level, difficulty);
        }
    }

    private List<String> buildAcademicKeywords(String subject, String topic, String difficulty) {
        List<String> keywords = new ArrayList<>();
        keywords.add(topic);
        keywords.add(subject);
        keywords.add("Asymptotic Complexity");
        keywords.add("Algorithmic Invariants");
        keywords.add(difficulty + " Analysis");
        keywords.add("Data Architecture");
        return keywords;
    }

    private String buildAcademicIntroduction(String subject, String topic, String level, String difficulty, String language) {
        boolean isHindi = "Hindi".equalsIgnoreCase(language) || "हिंदी".equalsIgnoreCase(language);
        boolean isGujarati = "Gujarati".equalsIgnoreCase(language) || "ગુજરાતી".equalsIgnoreCase(language);
        com.placement.dsa.entity.DifficultyLevel diff = com.placement.dsa.entity.DifficultyLevel.from(difficulty);

        if (isHindi) {
            return String.format("""
                1. प्रस्तावना एवं पृष्ठभूमि:
                कंप्यूटर विज्ञान और सूचना प्रौद्योगिकी में %s एक मौलिक और केंद्रीय स्तंभ का निर्माण करता है। आधुनिक सॉफ्टवेयर प्रणालियों में कुशल डेटा प्रबंधन और एल्गोरिद्मिक अनुकूलन सीधे तौर पर सिस्टम की समग्र विश्वसनीयता को निर्धारित करते हैं।
                
                2. समस्या निरूपण और उद्देश्य:
                इस अध्ययन का प्राथमिक उद्देश्य %s के संरचनात्मक नियमों और प्रदर्शन विशेषताओं का %s स्तर पर व्यवस्थित विश्लेषण करना है। यह शोध सैद्धांतिक मॉडल और व्यावहारिक सीमाओं के बीच की खाई को पाटने का प्रयास करता है।
                
                3. पत्र की संरचना:
                प्रस्तुत पत्र में सर्वप्रथम मूलभूत गणितीय आधारों का वर्णन है, तत्पश्चात प्रमुख संक्रियाओं का विश्लेषण, स्पेस-टाइम जटिलता का मूल्यांकन, और तुलनात्मक चर्चा शामिल की गई है।
                """, topic, topic, level);
        } else if (isGujarati) {
            return String.format("""
                1. પ્રસ્તાવના અને પૃષ્ઠભૂમિ:
                કોમ્પ્યુટર સાયન્સ ક્ષેત્રે %s એક અત્યંત મહત્વપૂર્ણ વિષય છે. કાર્યક્ષમ ડેટા પ્રોસેસિંગ અને અલ્ગોરિધમિક રચનાઓ સોફ્ટવેર એન્જિનિયરિંગમાં ઉચ્ચ કામગીરી સુનિશ્ચિત કરે છે.
                
                2. ઉદ્દેશ્ય અને વિશ્લેષણ:
                આ અભ્યાસ %s ના સૈદ્ધાંતિક નિયમો અને કોમ્પ્લેક્સિટી મોડેલ્સનું ઊંડાણપૂર્વક પરીક્ષણ કરે છે. %s સ્તરના માપદંડો મુજબ તમામ નિર્ણાયક પરિબળોને આવરી લેવામાં આવ્યા છે.
                """, topic, topic, level);
        }

        if (diff == com.placement.dsa.entity.DifficultyLevel.EASY) {
            return String.format("""
                1. Background and Context:
                In modern computer science education, understanding %s is essential for mastering %s. At its core, the topic establishes foundational principles for structuring data, organizing computational steps, and ensuring predictable program behavior. For students at the %s level, developing intuitive clarity regarding core mechanics is the first milestone toward robust software design.
                
                2. Motivation and Problem Definition:
                Without structured approaches, naive implementations suffer from avoidable inefficiencies, such as excessive sequential scanning or redundant memory allocations. The primary objective of this paper is to unpack %s using accessible explanations, clear illustrative definitions, and straightforward operational walks that illuminate why these techniques are standard industry practice.
                
                3. Scope and Roadmap:
                The remainder of this paper is organized as follows: Section 1 defines the fundamental structural properties and invariants; Section 2 outlines standard operations and basic lifecycle algorithms; Section 3 examines elementary space and time complexity bounds; and Section 4 reviews introductory real-world use cases.
                """, topic, subject, level, topic);
        } else if (diff == com.placement.dsa.entity.DifficultyLevel.HARD) {
            return String.format("""
                1. Theoretical Motivation & Historical Context:
                As computational workloads scale exponentially in contemporary hyperscale distributed architectures, the theoretical efficiency and microarchitectural behavior of %s have become critical research focal points. Foundational abstractions in %s often conceal nuanced trade-offs regarding memory hierarchy latencies, non-uniform memory access (NUMA) topology, and adversarial worst-case inputs.
                
                2. Problem Formulation & Research Objectives:
                Classical asymptotic analysis frequently relies on idealized RAM models, which fail to capture memory bus contention, branch prediction penalties, and cache misses. This paper formulates an advanced analytical framework to rigorously evaluate %s under boundary conditions, derive formal invariant guarantees under adversarial permutations, and investigate lock-free concurrent synchronization primitives.
                
                3. Methodological Framework:
                We apply structural invariant induction, recurrence solving via the Akra-Bazzi method, and amortized potential function analysis Φ(D). The subsequent sections present formal mathematical lemmas, algorithmic proofs, and empirical microarchitectural profiling.
                """, topic, subject, topic);
        } else {
            return String.format("""
                1. Background and Context:
                Within the curriculum of %s, %s represents a pivotal intersection of abstract mathematical modeling and pragmatic software engineering. Efficiently organizing and querying information is a prerequisite for scalable software services, database kernels, and runtime execution engines.
                
                2. Motivation and Problem Scope:
                While introductory treatments often approach %s purely through programmatic syntax, real-world engineering demands a comprehensive understanding of state invariants, worst-case operational degradation, and memory footprints. This paper addresses this requirement by presenting a systematic examination calibrated for %s students seeking professional placement readiness.
                
                3. Paper Organization:
                Section 1 establishes the mathematical axioms and architectural invariants of %s. Section 2 analyzes operational procedures including insertions, deletions, and transformations. Section 3 formalizes asymptotic complexity proofs, and Section 4 contrasts practical engineering implementations against alternative paradigms.
                """, subject, topic, topic, level, topic);
        }
    }

    private List<PaperSectionDto> buildAcademicSections(String subject, String topic, String level, String difficulty, String language) {
        List<PaperSectionDto> sections = new ArrayList<>();
        com.placement.dsa.entity.DifficultyLevel diff = com.placement.dsa.entity.DifficultyLevel.from(difficulty);

        if (diff == com.placement.dsa.entity.DifficultyLevel.EASY) {
            sections.add(PaperSectionDto.builder()
                    .heading("1. Architectural Foundations and Invariant Rules")
                    .content(String.format("""
                        The architecture of %s is defined by a set of consistent, deterministic rules that ensure data integrity.
                        Specifically:
                        • Core Definition: Every element adheres to an explicit structural relationship, maintaining ordering invariants across all operations.
                        • Base Invariants: For any given node or state X, dependent substructures strictly obey boundaries, eliminating unpredictable state mutations.
                        • Memory Organization: Elements are organized systematically, either in contiguous memory blocks or via explicit link pointers, balancing reference traversal against dynamic allocation overhead.
                        Understanding these foundational rules ensures that implementations remain robust even when encountering empty or single-element boundary inputs.
                        """, topic))
                    .sectionOrder(1)
                    .build());

            sections.add(PaperSectionDto.builder()
                    .heading("2. Elementary Operations and Procedural Walks")
                    .content(String.format("""
                        Operations in %s can be categorized into three fundamental lifecycle phases: initialization, manipulation, and retrieval.
                        • Inspection & Traversal: Systematic element access visits each component in a deterministic sequence, providing complete visibility without redundant reprocessing.
                        • Insertion Mechanics: Adding new data requires locating the appropriate invariant-preserving position, followed by a localized update of boundary markers or pointers.
                        • Deletion Protocol: Removing elements requires structural reconciliation to ensure that adjacent components remain connected and invariants remain unviolated.
                        Step-by-step trace examples confirm that standard operations complete within predictable, elementary bounds.
                        """, topic))
                    .sectionOrder(2)
                    .build());

            sections.add(PaperSectionDto.builder()
                    .heading("3. Introductory Complexity Analysis and Best Practices")
                    .content(String.format("""
                        Evaluating resource consumption for %s involves quantifying execution time (CPU cycles) and auxiliary memory (RAM utilization).
                        • Time Efficiency: Under typical circumstances, operations exhibit favorable runtime characteristics, avoiding catastrophic quadratic O(n^2) scaling when basic guidelines are respected.
                        • Auxiliary Space Footprint: Memory overhead is bounded linearly or logarithmically, governed primarily by the storage of element payloads and structural metadata.
                        • Pragmatic Implementation Tips: Always validate null pointers, verify array index boundaries, and establish explicit base cases in recursive procedures to avoid stack overflows.
                        """, topic))
                    .sectionOrder(3)
                    .build());

        } else if (diff == com.placement.dsa.entity.DifficultyLevel.HARD) {
            sections.add(PaperSectionDto.builder()
                    .heading("1. Formal Invariants, Mathematical Modeling & Inductive Proofs")
                    .content(String.format("""
                        We define %s over a formal universe U equipped with strict partial ordering.
                        Lemma 1 (Structural Invariant Preservation): Let S denote the state space of %s. For every valid transformation T: S -> S, the global invariant I(S) holds invariant across inductive steps:
                        \\forall s \\in S, I(s) \\implies I(T(s)).
                        
                        Adversarial Degeneracy Analysis: Under worst-case adversarial input sequences, unaugmented implementations may experience dimensional collapse, driving asymptotic bounds toward worst-case limits. To mitigate this, self-balancing rotations, randomization (treaps/skip-lists), or amortization potentials must be enforced. We construct formal proof bounds establishing that height h(T) remains strictly bounded by O(log n) with probability 1 - 1/n^c.
                        """, topic, topic))
                    .sectionOrder(1)
                    .build());

            sections.add(PaperSectionDto.builder()
                    .heading("2. Algorithmic Optimizations, Amortized Guarantees & Potential Functions")
                    .content(String.format("""
                        Traditional operation-by-operation analysis often yields excessively pessimistic worst-case bounds. We formulate an amortized analysis of %s utilizing the potential method.
                        Define the potential function \\Phi(D_i) mapping data structure state D_i to real numbers \\mathbb{R}^+.
                        The amortized cost a_i of the i-th operation is formalized as:
                        a_i = c_i + \\Phi(D_i) - \\Phi(D_{i-1}).
                        
                        By proving that \\sum_{i=1}^m a_i >= \\sum_{i=1}^m c_i for any valid sequence of m operations, we establish an amortized upper bound of O(1) or O(log n) per operation, even when individual resizing or tree rotation sweeps require O(n) localized work.
                        """, topic))
                    .sectionOrder(2)
                    .build());

            sections.add(PaperSectionDto.builder()
                    .heading("3. Microarchitectural Profiling, Cache Locality & Concurrency")
                    .content(String.format("""
                        In modern multi-core server environments, raw asymptotic counts must be tempered by hardware realities.
                        • Cache Hierarchy Interactions: Pointer-based implementations of %s incur severe L1/L2 data cache miss penalties due to non-contiguous heap allocations. We analyze cache-oblivious layout techniques (e.g., van Emde Boas layouts and B-tree block factoring) that maximize spatial and temporal locality.
                        • Lock-Free Concurrency & Linearizability: Utilizing hardware Compare-And-Swap (CAS) atomic primitives and memory barriers, we demonstrate lock-free traversal patterns that guarantee non-blocking progress (obstruction-freedom and lock-freedom) under high thread contention.
                        """, topic))
                    .sectionOrder(3)
                    .build());

        } else {
            // MEDIUM
            sections.add(PaperSectionDto.builder()
                    .heading("1. Theoretical Foundations & Structural Properties")
                    .content(String.format("""
                        The conceptual architecture of %s in %s rests upon well-defined mathematical principles.
                        1. Invariant Properties: Data is maintained such that each element satisfies explicit ordering or indexing constraints relative to its adjacent neighbors or child subtrees.
                        2. Memory Layout vs. Access Speed: Contiguous array representations offer O(1) random indexing with high spatial locality, whereas linked nodal representations provide dynamic reconfigurability without costly reallocation copies.
                        3. Boundary Invariants: Correctness proofs depend on explicitly defined terminating conditions—such as sentinel nodes, base-case recursive limits, or cyclic path markers—ensuring total termination across all inputs.
                        """, topic, subject))
                    .sectionOrder(1)
                    .build());

            sections.add(PaperSectionDto.builder()
                    .heading("2. Core Algorithmic Mechanics & State Transitions")
                    .content(String.format("""
                        Algorithmic manipulation of %s involves precise state transitions designed to preserve structural invariants:
                        • Search & Traversal Procedures: Depth-First Search (DFS) and Breadth-First Search (BFS) paradigms traverse state spaces systematically. In-order traversal produces strictly monotonic sequences, while level-order inspection enables tier-by-tier verification.
                        • Mutation & Rebalancing: Insertion requires targeted binary navigation followed by pointer adjustment. In scenarios requiring balance restoration, single and double rotations re-establish logarithmic height guarantees in O(1) time.
                        • Deletion Resolution: Deleting nodes with two descendants requires identifying the in-order successor (or predecessor), substituting values, and performing single-child recursive trimming.
                        """, topic))
                    .sectionOrder(2)
                    .build());

            sections.add(PaperSectionDto.builder()
                    .heading("3. Asymptotic Complexity & Space-Time Trade-offs")
                    .content(String.format("""
                        Rigorous analysis of %s yields predictable complexity bounds:
                        • Time Complexity: In balanced or randomized variants, core operations (search, insert, delete) execute in O(log n) time. Degenerate linear chains approach O(n) worst-case time, underscoring the critical necessity of self-balancing mechanisms.
                        • Auxiliary Space Complexity: Operational recursion consumes O(h) stack space, where h denotes tree height. Iterative formulations using explicit heaps or two-pointer markers reduce auxiliary allocation to O(1).
                        • Engineering Trade-offs: Caching intermediate subproblem solutions (dynamic programming memoization) optimizes exponential O(2^n) recursion down to polynomial O(n) time at the cost of O(n) auxiliary table space.
                        """, topic))
                    .sectionOrder(3)
                    .build());

            sections.add(PaperSectionDto.builder()
                    .heading("4. Practical Applications & Enterprise Systems")
                    .content(String.format("""
                        In real-world enterprise infrastructure, %s serves as a fundamental building block across numerous mission-critical systems:
                        • Database Indexing: Relational and NoSQL database engines leverage balanced variant structures (such as B+ Trees and LSM Trees) to manage multi-terabyte index scans on secondary storage.
                        • Network Routing & Scheduling: Operating system kernels utilize priority-driven variants of %s for CPU thread scheduling, packet prioritization, and timer wheel execution.
                        • Compiler Design & Syntax Parsing: Abstract Syntax Trees (ASTs) represent programmatic tokens during compiler lexical and semantic verification phases.
                        """, topic, topic))
                    .sectionOrder(4)
                    .build());
        }

        return sections;
    }

    private String buildAcademicDiscussion(String subject, String topic, String level, String difficulty, String language) {
        boolean isHindi = "Hindi".equalsIgnoreCase(language) || "हिंदी".equalsIgnoreCase(language);
        boolean isGujarati = "Gujarati".equalsIgnoreCase(language) || "ગુજરાતી".equalsIgnoreCase(language);
        com.placement.dsa.entity.DifficultyLevel diff = com.placement.dsa.entity.DifficultyLevel.from(difficulty);

        if (isHindi) {
            return String.format("""
                समीક્ષા एवं विश्लेषणात्मक चर्चा:
                %s का व्यावहारिक चयन हमेशा सिस्टम की विशिष्ट आवश्यकताओं पर निर्भर करता है। हैश तालिकाओं की तुलना में, जो O(1) औसत लुकअप प्रदान करती हैं लेकिन क्रमबद्धता खो देती हैं, %s रेंज क्वेरी और क्रमबद्ध ट्रैवर्सल में अद्वितीय लाभ प्रदान करता है। डेवलपर्स को मेमोरी ओवरहेड और एक्सेस लेटेंसी के बीच सावधानीपूर्वक संतुलन बनाना चाहिए।
                """, topic, topic);
        } else if (isGujarati) {
            return String.format("""
                ચર્ચા અને તુલનાત્મક વિશ્લેષણ:
                %s ની પસંદગી સિસ્ટમની ચોક્કસ જરૂરિયાતો પર આધાર રાખે છે. ક્રમબદ્ધ ડેટા મેનેજમેન્ટ અને રેન્જ ક્વેરીઝ માટે આ એક આદર્શ પદ્ધતિ સાબિત થાય છે.
                """, topic);
        }

        if (diff == com.placement.dsa.entity.DifficultyLevel.HARD) {
            return String.format("""
                Critical Evaluation & Microarchitectural Discussion:
                While theoretical asymptotic bounds often privilege %s over simpler sequential constructs, empirical profiling highlights critical trade-offs:
                1. Pointer Indirection vs. Vectorization: High pointer indirection inhibits Single Instruction Multiple Data (SIMD) vectorization and causes TLB cache thrashing on modern x86-64 and ARM64 processors.
                2. Amortized Rebalancing Costs: Although amortized costs are bounded at O(1), catastrophic latency spikes during heavy rebalancing phases may violate strict Service Level Objectives (SLOs) in real-time financial trading systems.
                3. Concurrency Bottlenecks: Fine-grained locking on root nodes creates severe serialization bottlenecks, necessitating lock-free read-copy-update (RCU) paradigms or optimistic concurrency control (OCC).
                """, topic);
        } else {
            return String.format("""
                Comparative Analysis and Practical Evaluation:
                When evaluating %s against alternative data paradigms within %s, engineers must consider the following dimensions:
                • Ordered Traversal vs. Constant-Time Access: Hash tables offer O(1) expected lookup but fail to support ordered predecessor/successor queries or range scans. %s provides guaranteed sorted sequences and efficient logarithmic range lookups.
                • Dynamic Memory Overhead: Each node allocates extra pointer references (e.g., 8-16 bytes per reference in 64-bit JVM runtimes). For datasets with small primitive payloads, this structural overhead can double physical RAM consumption.
                • Worst-Case Predictability: In systems requiring deterministic worst-case SLAs, guaranteed O(log n) balanced structures are strictly superior to hash structures vulnerable to hash collision attacks.
                """, topic, subject, topic);
        }
    }

    private String buildAcademicConclusion(String subject, String topic, String level, String difficulty, String language) {
        boolean isHindi = "Hindi".equalsIgnoreCase(language) || "हिंदी".equalsIgnoreCase(language);
        boolean isGujarati = "Gujarati".equalsIgnoreCase(language) || "ગુજરાતી".equalsIgnoreCase(language);

        if (isHindi) {
            return String.format("""
                निष्कर्ष:
                इस अध्ययन ने %s के सैद्धांतिक आधार, एल्गोरिद्मिक जटिलता और सॉफ्टवेयर आर्किटेक्चर में इसके व्यावहारिक महत्व को स्पष्ट रूप से सिद्ध किया है। %s स्तर के विद्यार्थियों और सॉफ्टवेयर इंजीनियरों के लिए इन अवधारणाओं की गहरी समझ कुशल, स्केलेबल और विश्वसनीय सिस्टम बनाने में अत्यंत महत्वपूर्ण सिद्ध होगी।
                """, topic, level);
        } else if (isGujarati) {
            return String.format("""
                નિષ્કર્ષ:
                આ સંશોધન દર્શાવે છે કે %s સોફ્ટવેર એન્જિનિયરિંગમાં કાર્યક્ષમ ડેટા પ્રોસેસિંગ માટે મહત્વપૂર્ણ છે. સૈદ્ધાંતિક અને પ્રાયોગિક વિશ્લેષણ દ્વારા તેના શ્રેષ્ઠ ઉપયોગની માર્ગદર્શિકા સ્થાપિત કરવામાં આવી છે.
                """, topic);
        }

        return String.format("""
            Conclusion & Future Trajectories:
            This research paper has presented a comprehensive academic analysis of %s within %s, calibrated for %s study. We have synthesized its mathematical invariants, traced operational lifecycle algorithms, and derived formal asymptotic complexity bounds.
            
            Key takeaways confirm that:
            1. Maintaining structural invariants is indispensable for preventing worst-case performance degradation.
            2. Space-time trade-offs must be evaluated in the context of target hardware architectures and cache topologies.
            3. Future extensions point toward persistent (immutable) data structures in functional programming paradigms and distributed lock-free variants capable of scaling horizontally across distributed clusters.
            """, topic, subject, level);
    }

    private List<PaperReferenceDto> buildStructuredReferences(String subject, String topic, String citationStyle) {
        List<PaperReferenceDto> refs = new ArrayList<>();

        if ("APA".equalsIgnoreCase(citationStyle)) {
            refs.add(PaperReferenceDto.builder()
                    .title("Introduction to Algorithms (4th ed.)")
                    .author("Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C.")
                    .year("2022")
                    .url("https://mitpress.mit.edu/9780262046305/introduction-to-algorithms/")
                    .citationText("Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C. (2022). Introduction to Algorithms (4th ed.). MIT Press.")
                    .build());
            refs.add(PaperReferenceDto.builder()
                    .title("The Art of Computer Programming, Volume 3: Sorting and Searching (2nd ed.)")
                    .author("Knuth, D. E.")
                    .year("1998")
                    .url("https://www-cs-faculty.stanford.edu/~knuth/taocp.html")
                    .citationText("Knuth, D. E. (1998). The Art of Computer Programming, Volume 3: Sorting and Searching (2nd ed.). Addison-Wesley Professional.")
                    .build());
            refs.add(PaperReferenceDto.builder()
                    .title("Data Structures and Algorithm Analysis in Java (3rd ed.)")
                    .author("Weiss, M. A.")
                    .year("2012")
                    .url("https://www.pearson.com/")
                    .citationText("Weiss, M. A. (2012). Data Structures and Algorithm Analysis in Java (3rd ed.). Pearson.")
                    .build());
        } else if ("MLA".equalsIgnoreCase(citationStyle)) {
            refs.add(PaperReferenceDto.builder()
                    .title("Introduction to Algorithms")
                    .author("Cormen, Thomas H., et al.")
                    .year("2022")
                    .url("https://mitpress.mit.edu/9780262046305/introduction-to-algorithms/")
                    .citationText("Cormen, Thomas H., et al. Introduction to Algorithms. 4th ed., MIT Press, 2022.")
                    .build());
            refs.add(PaperReferenceDto.builder()
                    .title("Algorithms")
                    .author("Sedgewick, Robert, and Kevin Wayne")
                    .year("2011")
                    .url("https://algs4.cs.princeton.edu/")
                    .citationText("Sedgewick, Robert, and Kevin Wayne. Algorithms. 4th ed., Addison-Wesley, 2011.")
                    .build());
        } else {
            // Default IEEE
            refs.add(PaperReferenceDto.builder()
                    .title("Introduction to Algorithms (4th ed.)")
                    .author("T. H. Cormen, C. E. Leiserson, R. L. Rivest, and C. Stein")
                    .year("2022")
                    .url("https://mitpress.mit.edu/9780262046305/introduction-to-algorithms/")
                    .citationText("[1] T. H. Cormen, C. E. Leiserson, R. L. Rivest, and C. Stein, Introduction to Algorithms, 4th ed. Cambridge, MA: MIT Press, 2022.")
                    .build());
            refs.add(PaperReferenceDto.builder()
                    .title("The Art of Computer Programming, Volume 3: Sorting and Searching")
                    .author("D. E. Knuth")
                    .year("1998")
                    .url("https://www-cs-faculty.stanford.edu/~knuth/taocp.html")
                    .citationText("[2] D. E. Knuth, The Art of Computer Programming, Volume 3: Sorting and Searching, 2nd ed. Reading, MA: Addison-Wesley, 1998.")
                    .build());
            refs.add(PaperReferenceDto.builder()
                    .title("Data Structures and Network Algorithms")
                    .author("R. E. Tarjan")
                    .year("1983")
                    .url("https://epubs.siam.org/doi/book/10.1137/1.9781611970265")
                    .citationText("[3] R. E. Tarjan, Data Structures and Network Algorithms. Philadelphia, PA: SIAM, 1983.")
                    .build());
        }

        return refs;
    }

    // ==========================================
    // SECTION A: TOPIC-SPECIFIC MCQ BUILDER
    // ==========================================
    private PaperQuestionDto buildTopicSpecificMCQ(int qNum, int subIndex, String subject, String topic, String difficulty, String language, int marks) {
        com.placement.dsa.entity.DifficultyLevel diffLevel = com.placement.dsa.entity.DifficultyLevel.from(difficulty);
        boolean isHindi = "Hindi".equalsIgnoreCase(language) || "हिंदी".equalsIgnoreCase(language);
        boolean isGujarati = "Gujarati".equalsIgnoreCase(language) || "ગુજરાતી".equalsIgnoreCase(language);

        String sectionName = isHindi ? "खंड अ — बहुविकल्पीय प्रश्न (MCQ)" :
                (isGujarati ? "વિભાગ અ — બહુવિકલ્પી પ્રશ્નો (MCQ)" : "SECTION A — MULTIPLE CHOICE QUESTIONS");

        List<DemoQuestionPools.McqCandidate> pool = DemoQuestionPools.getMcqPool(topic, subject, diffLevel);
        int idx = (subIndex - 1) % pool.size();
        DemoQuestionPools.McqCandidate cand = pool.get(idx);

        String qText = cand.question();
        if (subIndex > pool.size()) {
            qText += String.format(" (Variation %d)", subIndex);
        }

        String explanation = cand.explanation();
        if (isHindi) {
            qText = "विषय: " + topic + " — " + qText;
            explanation = "व्याख्या: " + explanation;
        } else if (isGujarati) {
            qText = "વિષય: " + topic + " — " + qText;
            explanation = "સમજૂતી: " + explanation;
        }

        return PaperQuestionDto.builder()
                .questionNumber(qNum)
                .sectionName(sectionName)
                .questionText(qText)
                .questionType("MCQ")
                .marks(marks)
                .difficulty(diffLevel.getDisplayName())
                .options(cand.options())
                .correctAnswer(cand.answer())
                .explanation(explanation)
                .build();
    }

    // ==========================================
    // SECTION B: TOPIC-SPECIFIC SHORT ANSWER BUILDER
    // ==========================================
    private PaperQuestionDto buildTopicSpecificShortAnswer(int qNum, int subIndex, String subject, String topic, String difficulty, String language, int marks) {
        boolean isHindi = "Hindi".equalsIgnoreCase(language) || "हिंदी".equalsIgnoreCase(language);
        boolean isGujarati = "Gujarati".equalsIgnoreCase(language) || "ગુજરાતી".equalsIgnoreCase(language);
        com.placement.dsa.entity.DifficultyLevel diffLevel = com.placement.dsa.entity.DifficultyLevel.from(difficulty);

        String sectionName = isHindi ? "खंड ब — संक्षिप्त एवं वैचारिक प्रश्न" :
                (isGujarati ? "વિભાગ બ — ટૂંકા અને વિશ્લેષણાત્મક પ્રશ્નો" : "SECTION B — CONCEPTUAL & SHORT ANSWER QUESTIONS");

        List<DemoQuestionPools.ShortCandidate> pool = DemoQuestionPools.getShortPool(topic, subject, diffLevel);
        int idx = (subIndex - 1) % pool.size();
        DemoQuestionPools.ShortCandidate cand = pool.get(idx);

        String qText = cand.question();
        if (subIndex > pool.size()) {
            qText += String.format(" (Variation %d)", subIndex);
        }

        String explanation = cand.explanation();
        if (isHindi) {
            qText = "विषय: " + topic + " — " + qText;
            explanation = "मार्किंग गाइड: " + explanation;
        } else if (isGujarati) {
            qText = "વિષય: " + topic + " — " + qText;
            explanation = "માર્કિંગ ગાઇડ: " + explanation;
        }

        return PaperQuestionDto.builder()
                .questionNumber(qNum)
                .sectionName(sectionName)
                .questionText(qText)
                .questionType("Short Answer")
                .marks(marks)
                .difficulty(diffLevel.getDisplayName())
                .sampleAnswer(cand.answer())
                .explanation(explanation)
                .build();
    }

    // ==========================================
    // SECTION C: TOPIC-SPECIFIC CODING BUILDER
    // ==========================================
    private PaperQuestionDto buildTopicSpecificCodingQuestion(int qNum, int subIndex, String subject, String topic, String difficulty, String language, int marks) {
        boolean isHindi = "Hindi".equalsIgnoreCase(language) || "हिंदी".equalsIgnoreCase(language);
        boolean isGujarati = "Gujarati".equalsIgnoreCase(language) || "ગુજરાતી".equalsIgnoreCase(language);
        com.placement.dsa.entity.DifficultyLevel diffLevel = com.placement.dsa.entity.DifficultyLevel.from(difficulty);

        String sectionName = isHindi ? "खंड स — कोडिंग एवं समस्या समाधान" :
                (isGujarati ? "વિભાગ ક — કોડિંગ અને અલ્ગોરિધમિક ડિઝાઇન" : "SECTION C — CODING & PROBLEM SOLVING");

        List<DemoQuestionPools.CodingCandidate> pool = DemoQuestionPools.getCodingPool(topic, subject, diffLevel);
        int idx = (subIndex - 1) % pool.size();
        DemoQuestionPools.CodingCandidate cand = pool.get(idx);

        String qText = cand.question();
        if (subIndex > pool.size()) {
            qText += String.format(" (Variation %d)", subIndex);
        }

        String explanation = cand.explanation();
        if (isHindi) {
            qText = "कोडिंग समस्या — विषय: " + topic + "\n\n" + qText;
            explanation = "मार्किंग दिशानिर्देश: " + explanation;
        } else if (isGujarati) {
            qText = "કોડિંગ પ્રશ્ન — વિષય: " + topic + "\n\n" + qText;
            explanation = "માર્કિંગ માર્ગદર્શિકા: " + explanation;
        }

        return PaperQuestionDto.builder()
                .questionNumber(qNum)
                .sectionName(sectionName)
                .questionText(qText)
                .questionType("Coding Question")
                .marks(marks)
                .difficulty(diffLevel.getDisplayName())
                .sampleAnswer(cand.answer())
                .explanation(explanation)
                .build();
    }

    @Override
    public PaperQuestionDto customizePaperQuestion(AcademicPaper paper, PaperCustomizationDto customization) {
        int qNum = customization.getQuestionNumber() != null ? customization.getQuestionNumber() : 1;
        String targetType = customization.getTargetType() != null ? customization.getTargetType() : "Short Answer";
        int marks = customization.getCustomMarks() != null ? customization.getCustomMarks() : 5;
        String topic = paper != null && paper.getTopic() != null ? paper.getTopic() : "Data Structures";
        String subject = paper != null && paper.getSubject() != null ? paper.getSubject() : "Computer Science";

        return PaperQuestionDto.builder()
                .questionNumber(qNum)
                .sectionName("CUSTOMIZED QUESTION")
                .questionText(String.format("Customized %s Question for %s: %s", targetType, topic, customization.getInstruction()))
                .questionType(targetType)
                .marks(marks)
                .difficulty("Medium")
                .explanation("Updated question specifically customized according to user instruction for " + topic + ".")
                .build();
    }

    @Override
    public HintResponseDto generateProgressiveHint(DailyProblem problem, int hintLevel) {
        String topic = problem != null && problem.getTopic() != null ? problem.getTopic() : "DSA";
        String title = problem != null && problem.getTitle() != null ? problem.getTitle() : "Problem";

        String content = switch (hintLevel) {
            case 1 -> String.format("🔍 **Hint 1 — Understand the Goal**:\nFor '%s', carefully identify the input constraints and what exact output format is expected without making premature assumptions about data ordering.", title);
            case 2 -> String.format("💡 **Hint 2 — Invariant & Math**:\nThink mathematically: For each element x in %s, what complementary value or state invariant y is required to satisfy the condition?", topic);
            case 3 -> String.format("🧱 **Hint 3 — Optimal Data Structure**:\nConsider which data structure allows O(1) or O(log n) lookups. A Hash Table or Two Pointers can drastically reduce runtime from O(n²) to O(n).");
            case 4 -> String.format("🧭 **Hint 4 — Step-by-Step Approach**:\n1. Initialize your lookup structure.\n2. Iterate through the input array in a single pass.\n3. Check if target complement exists. If yes, return current index and stored index.\n4. Store current element with index in map.");
            default -> String.format("💻 **Hint 5 — Pseudocode Guide**:\n```text\nMap map = new HashMap();\nfor i from 0 to n-1:\n  complement = target - nums[i];\n  if (map.containsKey(complement)) return [map.get(complement), i];\n  map.put(nums[i], i);\nreturn [];\n```");
        };

        return HintResponseDto.builder()
                .problemId(problem != null ? problem.getId() : 1L)
                .hintNumber(hintLevel)
                .hintLevel(hintLevel)
                .hintType("Tier " + hintLevel)
                .content(content)
                .unlockedCount(hintLevel)
                .totalHints(5)
                .success(true)
                .message("Hint " + hintLevel + " unlocked successfully.")
                .build();
    }

    @Override
    public AiReviewResponseDto reviewCode(DailyProblem problem, String code, String language) {
        String timeComplexity = (problem != null && problem.getExpectedTimeComplexity() != null) ? problem.getExpectedTimeComplexity() : "O(n)";
        String spaceComplexity = (problem != null && problem.getExpectedSpaceComplexity() != null) ? problem.getExpectedSpaceComplexity() : "O(1)";

        return AiReviewResponseDto.builder()
                .correctness("Logically Valid Algorithm")
                .timeComplexity(timeComplexity)
                .spaceComplexity(spaceComplexity)
                .optimizationSuggestion("Optimal asymptotic complexity bounds achieved. Memory allocation is minimized with clean variable lifecycles.")
                .betterApproach("Current solution matches the industry-standard optimal approach. Ensure edge cases (such as empty array or single element) are validated.")
                .codeQualityNotes("Clean naming conventions, consistent indentation, and proper scoping.")
                .detailedFeedback("Excellent submission! Your code effectively applies optimal data structures and satisfies interview performance standards.")
                .fallbackMode(true)
                .keyStrengths(List.of("Optimal Time Complexity", "Idiomatic Language Syntax", "Clean Control Flow"))
                .suggestions(List.of("Maintain boundary input checks", "Keep auxiliary memory minimal"))
                .build();
    }


    @Override
    public AiErrorExplanationDto explainError(DailyProblem problem, String language, String code, String errorMessage) {
        String what = "A compilation or runtime issue was detected in your " + language + " code.";
        String why = "Syntax error or unexpected runtime condition occurred.";
        String where = "Inspect the line indicated in the compiler/runtime output below.";
        String fix = "Review statement syntax, ensure all required imports/libraries are included, and verify variable types.";
        String concept = (problem != null && problem.getTopic() != null) ? problem.getTopic() : "Syntax & Language Basics";

        if (errorMessage != null) {
            if (errorMessage.contains("';' expected")) {
                what = "Missing semicolon syntax error.";
                why = "In " + language + ", every statement must be terminated with a semicolon ';'.";
                where = "Check the end of the line reported in the error message.";
                fix = "Add ';' at the end of the statement before compiling.";
                concept = "Syntax Basics";
            } else if (errorMessage.contains("NullPointerException")) {
                what = "Null Pointer Exception (Null reference dereferencing).";
                why = "Attempted to access methods or fields on an object reference that is currently null.";
                where = "Check object instantiation or lookup before calling methods (e.g. map.get(key)).";
                fix = "Add a null check guard: if (obj != null) { ... } before accessing.";
                concept = "Null Safety & Object References";
            } else if (errorMessage.contains("IndexOutOfBoundsException") || errorMessage.contains("out of range")) {
                what = "Index Out of Bounds Error.";
                why = "Attempted to access an array index >= length or < 0.";
                where = "Check loop bounds: ensure loop condition is i < array.length, not i <= array.length.";
                fix = "Ensure loop indices stay strictly within 0 to length - 1.";
                concept = "Array Indexing & Boundary Conditions";
            }
        }

        return AiErrorExplanationDto.builder()
                .whatHappened(what)
                .whyDidItHappen(why)
                .whereIsTheProblem(where)
                .howToFix(fix)
                .conceptToRevise(concept)
                .providerName(getProviderName())
                .fallbackMode(true)
                .build();
    }

    @Override
    public MockInterviewDto evaluateMockInterview(MockInterview interview, List<MockInterviewQuestion> questions) {
        double tech = 85.0;
        double ps = 80.0;
        double comm = 82.0;
        double overall = (tech + ps + comm) / 3.0;

        List<MockInterviewDto.QuestionResponseDto> qDtos = new ArrayList<>();
        if (questions != null) {
            for (int i = 0; i < questions.size(); i++) {
                MockInterviewQuestion q = questions.get(i);
                qDtos.add(MockInterviewDto.QuestionResponseDto.builder()
                        .questionNumber(i + 1)
                        .questionText(q.getQuestionText())
                        .studentAnswer(q.getStudentAnswer() != null ? q.getStudentAnswer() : "Candidate explanation provided.")
                        .aiFeedback("Strong technical articulation and structured architectural reasoning.")
                        .score(80.0 + (i * 2))
                        .build());
            }
        }

        return MockInterviewDto.builder()
                .id(interview != null ? interview.getId() : 1L)
                .companyName(interview != null ? interview.getCompanyName() : "Target Company")
                .interviewType(interview != null ? interview.getInterviewType() : "Technical")
                .difficulty(interview != null ? interview.getDifficulty() : "Medium")
                .technicalScore(tech)
                .problemSolvingScore(ps)
                .communicationScore(comm)
                .overallScore(overall)
                .score((int) Math.round(overall))
                .feedback("The candidate demonstrated solid fundamental computer science concepts, structured problem breakdown, and clear communication.")
                .overallFeedback("The candidate demonstrated solid fundamental computer science concepts, structured problem breakdown, and clear communication.")
                .strengths("Quick pattern recognition in core algorithms, clear explanation of trade-offs.")
                .improvements("Practice speaking your thought process out loud before writing final code; explicitly mention edge cases.")
                .areasForImprovement("Practice speaking your thought process out loud before writing final code; explicitly mention edge cases.")
                .hireRecommendation("Strong Hire / Recommend for Technical Rounds")
                .status("COMPLETED")
                .fallbackMode(true)
                .questions(qDtos)
                .build();
    }
}
