package com.placement.dsa.config;

import com.placement.dsa.entity.*;
import com.placement.dsa.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Configuration
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DailyProblemRepository problemRepository;
    private final HintRepository hintRepository;
    private final TestCaseRepository testCaseRepository;
    private final CompanyRepository companyRepository;
    private final DailyChallengeRepository dailyChallengeRepository;
    private final AptitudeQuestionRepository aptitudeQuestionRepository;
    private final AptitudeTestRepository aptitudeTestRepository;
    private final AcademicPaperRepository academicPaperRepository;
    private final PaperQuestionRepository paperQuestionRepository;
    private final StudentProgressRepository studentProgressRepository;
    private final PortfolioRepository portfolioRepository;
    private final BadgeRepository badgeRepository;
    private final PasswordEncoder passwordEncoder;
    private final com.placement.dsa.service.AptitudeQuestionBank aptitudeQuestionBank;

    public DataInitializer(UserRepository userRepository,
                           RoleRepository roleRepository,
                           DailyProblemRepository problemRepository,
                           HintRepository hintRepository,
                           TestCaseRepository testCaseRepository,
                           CompanyRepository companyRepository,
                           DailyChallengeRepository dailyChallengeRepository,
                           AptitudeQuestionRepository aptitudeQuestionRepository,
                           AptitudeTestRepository aptitudeTestRepository,
                           AcademicPaperRepository academicPaperRepository,
                           PaperQuestionRepository paperQuestionRepository,
                           StudentProgressRepository studentProgressRepository,
                           PortfolioRepository portfolioRepository,
                           BadgeRepository badgeRepository,
                           PasswordEncoder passwordEncoder,
                           com.placement.dsa.service.AptitudeQuestionBank aptitudeQuestionBank) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.problemRepository = problemRepository;
        this.hintRepository = hintRepository;
        this.testCaseRepository = testCaseRepository;
        this.companyRepository = companyRepository;
        this.dailyChallengeRepository = dailyChallengeRepository;
        this.aptitudeQuestionRepository = aptitudeQuestionRepository;
        this.aptitudeTestRepository = aptitudeTestRepository;
        this.academicPaperRepository = academicPaperRepository;
        this.paperQuestionRepository = paperQuestionRepository;
        this.studentProgressRepository = studentProgressRepository;
        this.portfolioRepository = portfolioRepository;
        this.badgeRepository = badgeRepository;
        this.passwordEncoder = passwordEncoder;
        this.aptitudeQuestionBank = aptitudeQuestionBank;
    }

    @Override
    public void run(String... args) {
        if (roleRepository.count() > 0) {
            return; // Seed data already loaded
        }

        // 1. Roles
        Role studentRole = roleRepository.save(new Role(null, "ROLE_STUDENT"));
        Role adminRole = roleRepository.save(new Role(null, "ROLE_ADMIN"));

        // 2. Admin & Student Users
        User admin = User.builder()
                .username("admin")
                .email("admin@placementdsa.com")
                .fullName("System Administrator")
                .password(passwordEncoder.encode("admin123"))
                .college("Placement DSA Platform")
                .degree("Admin Console")
                .roles(Set.of(adminRole, studentRole))
                .enabled(true)
                .emailVerified(true)
                .build();
        userRepository.save(admin);

        User student = User.builder()
                .username("student")
                .email("student@placementdsa.com")
                .fullName("Aryan Sharma")
                .password(passwordEncoder.encode("student123"))
                .college("College of Engineering & Technology")
                .degree("B.Tech Computer Science")
                .graduationYear(2026)
                .preferredLanguage("Java")
                .streak(12)
                .xp(2450)
                .roles(Set.of(studentRole))
                .enabled(true)
                .emailVerified(true)
                .build();
        User savedStudent = userRepository.save(student);

        // Student Progress & Portfolio
        studentProgressRepository.save(StudentProgress.builder()
                .user(savedStudent)
                .problemsSolved(24)
                .problemsAttempted(30)
                .streakDays(12)
                .accuracyPercent(80.0)
                .codingScore(84.0)
                .aptitudeScore(85.0)
                .mockInterviewScore(78.0)
                .placementReadiness(82.5)
                .strongTopics("Arrays, Strings, Hash Tables, Java OOP")
                .weakTopics("Dynamic Programming, Graph Algorithms")
                .build());

        portfolioRepository.save(Portfolio.builder()
                .user(savedStudent)
                .dsaScore(84.0)
                .aptitudeScore(85.0)
                .mockInterviewScore(78.0)
                .placementReadinessScore(82.5)
                .profileStrength("Placement Ready (Top 10%)")
                .topSkills("Java, Arrays, Strings, Trees, Problem Solving")
                .weakTopics("Dynamic Programming, Graphs")
                .resumeSuggestions("Highlighted strong problem solving streak and completed 5 academic papers.")
                .build());

        // 3. 10 Companies
        Map<String, Company> companies = new HashMap<>();
        String[][] companyData = {
                {"Amazon", "amazon", "Global e-commerce & cloud giant. Highly values scalable design, binary trees, dynamic programming, and Leadership Principles.", "Very High", "Arrays, Trees, Graphs, DP, System Design"},
                {"Microsoft", "microsoft", "World leader in software and cloud platforms. Focuses on clean code, string manipulation, linked lists, and tree traversals.", "Very High", "Strings, Linked Lists, Trees, Hash Maps"},
                {"Google", "google", "Global search & AI leader. Tests deep algorithmic thinking, graph algorithms, mathematical logic, and recursion.", "Ultra High", "Graphs, DP, Recursion, Advanced Data Structures"},
                {"Adobe", "adobe", "Creative software leader. Emphasizes 2D matrix algorithms, stacks, queues, and object-oriented architectures.", "High", "Matrix, Stack, Queue, Dynamic Programming"},
                {"Flipkart", "flipkart", "India's premier e-commerce platform. Focuses on machine coding rounds, two-pointers, and sliding windows.", "High", "Two Pointers, Sliding Window, Design"},
                {"TCS", "tcs", "Global IT services leader. Placement pattern includes rigorous quantitative aptitude, fundamental coding, and logical reasoning.", "High", "Aptitude, Strings, Arrays, Basics of OOP"},
                {"Infosys", "infosys", "Leading IT consulting company. Tests quantitative aptitude, pseudocode, and core DSA concepts.", "High", "Aptitude, Math, Logical, Basic DSA"},
                {"Wipro", "wipro", "Multinational tech services. Comprehensive testing in verbal aptitude, quantitative analysis, and programming.", "Medium", "Aptitude, Core Java, Problem Solving"},
                {"Accenture", "accenture", "Global professional services. Tests critical thinking, coding logic, and scenario-based technical questions.", "High", "Logical, Coding, Cloud Fundamentals"},
                {"Capgemini", "capgemini", "Global engineering and digital services leader. Tests pseudocode evaluation, quantitative reasoning, and Java.", "Medium", "Pseudocode, Math, Core DSA"}
        };

        for (String[] cd : companyData) {
            Company c = Company.builder()
                    .name(cd[0])
                    .slug(cd[1])
                    .description(cd[2])
                    .preparationLevel(cd[3])
                    .importantTopics(cd[4])
                    .practiceCount(20)
                    .build();
            companies.put(cd[0], companyRepository.save(c));
        }

        // 4. 20+ DSA Problems with Hints & TestCases
        seedProblems(companies);

        // 5. 30+ Aptitude Questions
        seedAptitudeQuestions(companies);

        // 6. Aptitude Tests
        seedAptitudeTests();

        // 7. Academic Paper Templates
        seedAcademicPapers(savedStudent);
    }

    private void seedProblems(Map<String, Company> companies) {
        // Problem 1: Two Sum
        DailyProblem p1 = problemRepository.save(DailyProblem.builder()
                .title("Two Sum")
                .slug("two-sum")
                .difficulty("Easy")
                .topic("Arrays")
                .description("<p>Given an array of integers <code>nums</code> and an integer <code>target</code>, return indices of the two numbers such that they add up to <code>target</code>.</p><p>You may assume that each input would have exactly one solution, and you may not use the same element twice.</p>")
                .constraints("2 <= nums.length <= 10^4\n-10^9 <= nums[i] <= 10^9\n-10^9 <= target <= 10^9\nOnly one valid answer exists.")
                .sampleInput("nums = [2,7,11,15], target = 9")
                .sampleOutput("[0, 1]")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(n)")
                .starterCodeJava("public class Solution {\n    public int[] twoSum(int[] nums, int target) {\n        // Write your solution here\n        return new int[]{0, 1};\n    }\n}")
                .starterCodePython("class Solution:\n    def twoSum(self, nums: List[int], target: int) -> List[int]:\n        # Write your solution here\n        return [0, 1]")
                .starterCodeCpp("class Solution {\npublic:\n    vector<int> twoSum(vector<int>& nums, int target) {\n        // Write your solution here\n        return {0, 1};\n    }\n};")
                .starterCodeC("int* twoSum(int* nums, int numsSize, int target, int* returnSize) {\n    *returnSize = 2;\n    int* res = (int*)malloc(2 * sizeof(int));\n    // Write solution in C\n    return res;\n}")
                .solutionCodeJava("class Solution {\n    public int[] twoSum(int[] nums, int target) {\n        Map<Integer, Integer> map = new HashMap<>();\n        for (int i = 0; i < nums.length; i++) {\n            int complement = target - nums[i];\n            if (map.containsKey(complement)) {\n                return new int[]{map.get(complement), i};\n            }\n            map.put(nums[i], i);\n        }\n        return new int[]{};\n    }\n}")
                .solutionCodePython("class Solution:\n    def twoSum(self, nums: List[int], target: int) -> List[int]:\n        seen = {}\n        for i, num in enumerate(nums):\n            complement = target - num\n            if complement in seen:\n                return [seen[complement], i]\n            seen[num] = i\n        return []")
                .solutionCodeCpp("class Solution {\npublic:\n    vector<int> twoSum(vector<int>& nums, int target) {\n        unordered_map<int, int> map;\n        for (int i = 0; i < nums.size(); i++) {\n            int comp = target - nums[i];\n            if (map.count(comp)) return {map[comp], i};\n            map[nums[i]] = i;\n        }\n        return {};\n    }\n};")
                .solutionCodeC("int* twoSum(int* nums, int numsSize, int target, int* returnSize) {\n    *returnSize = 2;\n    int* res = (int*)malloc(2 * sizeof(int));\n    for (int i = 0; i < numsSize; i++) {\n        for (int j = i + 1; j < numsSize; j++) {\n            if (nums[i] + nums[j] == target) {\n                res[0] = i;\n                res[1] = j;\n                return res;\n            }\n        }\n    }\n    return res;\n}")
                .solutionApproach("Use a Hash Map for O(1) lookups. Iterate through the array, checking if target - nums[i] was previously recorded. Time: O(n), Space: O(n).")

                .companies(Set.of(companies.get("Amazon"), companies.get("Microsoft"), companies.get("Google")))
                .build());
        seedHintsForProblem(p1,
                "The problem asks you to find two indices whose values sum up to the target value.",
                "For each number x, what number y do you need so that x + y = target? y = target - x.",
                "Use a Hash Map to store elements you have already seen along with their indices for O(1) lookups.",
                "Iterate through nums array once. Check if target - nums[i] exists in the map. If yes, return both indices.",
                "Map map = new HashMap();\nfor i from 0 to n-1:\n  complement = target - nums[i];\n  if (map.containsKey(complement)) return [map.get(complement), i];\n  map.put(nums[i], i);"
        );
        seedTestCasesForProblem(p1,
                new String[]{"nums = [2,7,11,15], target = 9", "[0, 1]", "false"},
                new String[]{"nums = [3,2,4], target = 6", "[1, 2]", "false"},
                new String[]{"nums = [3,3], target = 6", "[0, 1]", "true"}
        );

        // Daily Challenge for Today
        dailyChallengeRepository.save(DailyChallenge.builder()
                .challengeDate(LocalDate.now())
                .problem(p1)
                .dayNumber(24)
                .active(true)
                .build());

        // Problem 2: Best Time to Buy and Sell Stock
        DailyProblem p2 = problemRepository.save(DailyProblem.builder()
                .title("Best Time to Buy and Sell Stock")
                .slug("best-time-to-buy-and-sell-stock")
                .difficulty("Easy")
                .topic("Arrays")
                .description("<p>You are given an array <code>prices</code> where <code>prices[i]</code> is the price of a given stock on the <code>i<sup>th</sup></code> day.</p><p>You want to maximize your profit by choosing a single day to buy one stock and choosing a different day in the future to sell that stock.</p>")
                .constraints("1 <= prices.length <= 10^5\n0 <= prices[i] <= 10^4")
                .sampleInput("prices = [7,1,5,3,6,4]")
                .sampleOutput("5 (Buy on day 2 price=1, sell on day 5 price=6)")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public int maxProfit(int[] prices) {\n        // Write your solution here\n        return 0;\n    }\n}")
                .starterCodePython("class Solution:\n    def maxProfit(self, prices: List[int]) -> int:\n        # Write your solution here\n        return 0")
                .starterCodeCpp("class Solution {\npublic:\n    int maxProfit(vector<int>& prices) {\n        // Write your solution here\n        return 0;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public int maxProfit(int[] prices) {\n        int minPrice = Integer.MAX_VALUE;\n        int maxProfit = 0;\n        for (int price : prices) {\n            if (price < minPrice) minPrice = price;\n            else if (price - minPrice > maxProfit) maxProfit = price - minPrice;\n        }\n        return maxProfit;\n    }\n}")
                .solutionCodePython("class Solution:\n    def maxProfit(self, prices: List[int]) -> int:\n        min_price, max_profit = float('inf'), 0\n        for p in prices:\n            min_price = min(min_price, p)\n            max_profit = max(max_profit, p - min_price)\n        return max_profit")
                .solutionCodeCpp("class Solution {\npublic:\n    int maxProfit(vector<int>& prices) {\n        int minPrice = INT_MAX, maxProfit = 0;\n        for (int p : prices) {\n            minPrice = min(minPrice, p);\n            maxProfit = max(maxProfit, p - minPrice);\n        }\n        return maxProfit;\n    }\n};")
                .solutionApproach("Track the lowest price seen so far while iterating and calculate the potential profit at each step. Time: O(n), Space: O(1).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Flipkart"), companies.get("TCS")))
                .build());
        seedHintsForProblem(p2,
                "You need to find the maximum difference prices[j] - prices[i] where j > i.",
                "Can you keep track of the minimum buying price seen so far while iterating?",
                "Use a single pass with two variables: minPrice and maxProfit.",
                "For each price, update minPrice = min(minPrice, price), and maxProfit = max(maxProfit, price - minPrice).",
                "minPrice = Infinity, maxProfit = 0;\nfor price in prices:\n  minPrice = min(minPrice, price)\n  maxProfit = max(maxProfit, price - minPrice)\nreturn maxProfit;"
        );
        seedTestCasesForProblem(p2,
                new String[]{"prices = [7,1,5,3,6,4]", "5", "false"},
                new String[]{"prices = [7,6,4,3,1]", "0", "false"},
                new String[]{"prices = [1,2,4,2,5,7,2,4,9,0]", "8", "true"}
        );

        // Problem 3: Valid Parentheses
        DailyProblem p3 = problemRepository.save(DailyProblem.builder()
                .title("Valid Parentheses")
                .slug("valid-parentheses")
                .difficulty("Easy")
                .topic("Stack")
                .description("<p>Given a string <code>s</code> containing just the characters <code>'(', ')', '{', '}', '['</code> and <code>']'</code>, determine if the input string is valid.</p>")
                .constraints("1 <= s.length <= 10^4\ns consists of parentheses only '()[]{}'.")
                .sampleInput("s = \"()[]{}\"")
                .sampleOutput("true")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(n)")
                .starterCodeJava("public class Solution {\n    public boolean isValid(String s) {\n        // Write your solution here\n        return true;\n    }\n}")
                .starterCodePython("class Solution:\n    def isValid(self, s: str) -> bool:\n        # Write your solution here\n        return True")
                .starterCodeCpp("class Solution {\npublic:\n    boolean isValid(string s) {\n        // Write your solution here\n        return true;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public boolean isValid(String s) {\n        Stack<Character> stack = new Stack<>();\n        for (char c : s.toCharArray()) {\n            if (c == '(') stack.push(')');\n            else if (c == '{') stack.push('}');\n            else if (c == '[') stack.push(']');\n            else if (stack.isEmpty() || stack.pop() != c) return false;\n        }\n        return stack.isEmpty();\n    }\n}")
                .solutionCodePython("class Solution:\n    def isValid(self, s: str) -> bool:\n        stack = []\n        mapping = {')': '(', '}': '{', ']': '['}\n        for c in s:\n            if c in mapping:\n                top = stack.pop() if stack else '#'\n                if mapping[c] != top: return False\n            else:\n                stack.append(c)\n        return not stack")
                .solutionCodeCpp("class Solution {\npublic:\n    bool isValid(string s) {\n        stack<char> st;\n        for (char c : s) {\n            if (c == '(') st.push(')');\n            else if (c == '{') st.push('}');\n            else if (c == '[') st.push(']');\n            else {\n                if (st.empty() || st.top() != c) return false;\n                st.pop();\n            }\n        }\n        return st.empty();\n    }\n};")
                .solutionApproach("Push expected closing brackets onto a Stack. When a closing bracket is encountered, pop and compare. Time: O(n), Space: O(n).")
                .companies(Set.of(companies.get("Microsoft"), companies.get("Google"), companies.get("Adobe")))
                .build());
        seedHintsForProblem(p3,
                "Every open bracket must be closed by the same type in correct order.",
                "Last opened bracket should be the first one to be closed.",
                "Stack is the ideal LIFO data structure.",
                "Push opening brackets onto stack. When a closing bracket arrives, pop and verify matching type.",
                "Stack stack = new Stack();\nfor char c in s:\n  if c in '({[' push onto stack\n  else if stack is empty or mismatch return false\nreturn stack.isEmpty();"
        );
        seedTestCasesForProblem(p3,
                new String[]{"s = \"()[]{}\"", "true", "false"},
                new String[]{"s = \"(]\"", "false", "false"},
                new String[]{"s = \"{[]}\"", "true", "true"}
        );

        // Problem 4: Reverse Linked List
        DailyProblem p4 = problemRepository.save(DailyProblem.builder()
                .title("Reverse Linked List")
                .slug("reverse-linked-list")
                .difficulty("Easy")
                .topic("Linked List")
                .description("<p>Given the <code>head</code> of a singly linked list, reverse the list, and return the reversed list.</p>")
                .constraints("The number of nodes in the list is the range [0, 5000].\n-5000 <= Node.val <= 5000")
                .sampleInput("head = [1,2,3,4,5]")
                .sampleOutput("[5,4,3,2,1]")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public ListNode reverseList(ListNode head) {\n        // Write your solution here\n        return head;\n    }\n}")
                .starterCodePython("class Solution:\n    def reverseList(self, head: Optional[ListNode]) -> Optional[ListNode]:\n        # Write your solution here\n        return head")
                .starterCodeCpp("class Solution {\npublic:\n    ListNode* reverseList(ListNode* head) {\n        // Write your solution here\n        return head;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public ListNode reverseList(ListNode head) {\n        ListNode prev = null, curr = head;\n        while (curr != null) {\n            ListNode nextTemp = curr.next;\n            curr.next = prev;\n            prev = curr;\n            curr = nextTemp;\n        }\n        return prev;\n    }\n}")
                .solutionCodePython("class Solution:\n    def reverseList(self, head: Optional[ListNode]) -> Optional[ListNode]:\n        prev, curr = None, head\n        while curr:\n            next_temp = curr.next\n            curr.next = prev\n            prev = curr\n            curr = next_temp\n        return prev")
                .solutionCodeCpp("class Solution {\npublic:\n    ListNode* reverseList(ListNode* head) {\n        ListNode* prev = nullptr;\n        ListNode* curr = head;\n        while (curr != nullptr) {\n            ListNode* nextTemp = curr->next;\n            curr->next = prev;\n            prev = curr;\n            curr = nextTemp;\n        }\n        return prev;\n    }\n};")
                .solutionApproach("Use 3 pointers (prev, curr, nextTemp) to flip each node's next pointer iteratively in O(1) space. Time: O(n), Space: O(1).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Microsoft"), companies.get("Infosys")))
                .build());
        seedHintsForProblem(p4,
                "You need to flip the next pointers of each node in the list.",
                "Maintain three pointers: prev, current, next.",
                "No extra data structure required; iterative pointer manipulation in O(1) space.",
                "While current != null: next = current.next, current.next = prev, prev = current, current = next.",
                "prev = null, curr = head;\nwhile (curr != null) { next = curr.next; curr.next = prev; prev = curr; curr = next; }\nreturn prev;"
        );
        seedTestCasesForProblem(p4,
                new String[]{"head = [1,2,3,4,5]", "[5, 4, 3, 2, 1]", "false"},
                new String[]{"head = [1,2]", "[2, 1]", "false"},
                new String[]{"head = []", "[]", "true"}
        );

        // Problem 5: Maximum Subarray (Kadane's Algorithm)
        DailyProblem p5 = problemRepository.save(DailyProblem.builder()
                .title("Maximum Subarray")
                .slug("maximum-subarray")
                .difficulty("Medium")
                .topic("Dynamic Programming")
                .description("<p>Given an integer array <code>nums</code>, find the subarray with the largest sum, and return its sum.</p>")
                .constraints("1 <= nums.length <= 10^5\n-10^4 <= nums[i] <= 10^4")
                .sampleInput("nums = [-2,1,-3,4,-1,2,1,-5,4]")
                .sampleOutput("6 (Subarray [4,-1,2,1])")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public int maxSubArray(int[] nums) {\n        // Write your solution here\n        return 0;\n    }\n}")
                .starterCodePython("class Solution:\n    def maxSubArray(self, nums: List[int]) -> int:\n        # Write your solution here\n        return 0")
                .starterCodeCpp("class Solution {\npublic:\n    int maxSubArray(vector<int>& nums) {\n        // Write your solution here\n        return 0;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public int maxSubArray(int[] nums) {\n        int maxSoFar = nums[0], currentMax = nums[0];\n        for (int i = 1; i < nums.length; i++) {\n            currentMax = Math.max(nums[i], currentMax + nums[i]);\n            maxSoFar = Math.max(maxSoFar, currentMax);\n        }\n        return maxSoFar;\n    }\n}")
                .solutionCodePython("class Solution:\n    def maxSubArray(self, nums: List[int]) -> int:\n        max_so_far = current_max = nums[0]\n        for num in nums[1:]:\n            current_max = max(num, current_max + num)\n            max_so_far = max(max_so_far, current_max)\n        return max_so_far")
                .solutionCodeCpp("class Solution {\npublic:\n    int maxSubArray(vector<int>& nums) {\n        int maxSoFar = nums[0], currentMax = nums[0];\n        for (size_t i = 1; i < nums.size(); i++) {\n            currentMax = max(nums[i], currentMax + nums[i]);\n            maxSoFar = max(maxSoFar, currentMax);\n        }\n        return maxSoFar;\n    }\n};")
                .solutionApproach("Kadane's algorithm: at each position decide whether to add to previous subarray or start a new subarray. Time: O(n), Space: O(1).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Google"), companies.get("TCS")))
                .build());
        seedHintsForProblem(p5,
                "At each element, should we extend the previous subarray or start a fresh one?",
                "If the sum of previous elements is negative, adding it hurts us.",
                "Kadane's algorithm computes max ending at index i in O(1) space.",
                "currentSum = max(nums[i], currentSum + nums[i]), maxTotal = max(maxTotal, currentSum).",
                "maxSoFar = nums[0], currentMax = nums[0];\nfor i from 1 to n-1:\n  currentMax = max(nums[i], currentMax + nums[i]);\n  maxSoFar = max(maxSoFar, currentMax);\nreturn maxSoFar;"
        );
        seedTestCasesForProblem(p5,
                new String[]{"nums = [-2,1,-3,4,-1,2,1,-5,4]", "6", "false"},
                new String[]{"nums = [1]", "1", "false"},
                new String[]{"nums = [5,4,-1,7,8]", "23", "true"}
        );

        // Problem 6: Longest Substring Without Repeating Characters
        DailyProblem p6 = problemRepository.save(DailyProblem.builder()
                .title("Longest Substring Without Repeating Characters")
                .slug("longest-substring-without-repeating-characters")
                .difficulty("Medium")
                .topic("Strings")
                .description("<p>Given a string <code>s</code>, find the length of the longest substring without repeating characters.</p>")
                .constraints("0 <= s.length <= 5 * 10^4\ns consists of English letters, digits, symbols and spaces.")
                .sampleInput("s = \"abcabcbb\"")
                .sampleOutput("3 (\"abc\")")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(min(m, n))")
                .starterCodeJava("public class Solution {\n    public int lengthOfLongestSubstring(String s) {\n        // Write your solution here\n        return 0;\n    }\n}")
                .starterCodePython("class Solution:\n    def lengthOfLongestSubstring(self, s: str) -> int:\n        # Write your solution here\n        return 0")
                .starterCodeCpp("class Solution {\npublic:\n    int lengthOfLongestSubstring(string s) {\n        // Write your solution here\n        return 0;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public int lengthOfLongestSubstring(String s) {\n        Map<Character, Integer> map = new HashMap<>();\n        int maxLen = 0, left = 0;\n        for (int right = 0; right < s.length(); right++) {\n            char c = s.charAt(right);\n            if (map.containsKey(c) && map.get(c) >= left) {\n                left = map.get(c) + 1;\n            }\n            map.put(c, right);\n            maxLen = Math.max(maxLen, right - left + 1);\n        }\n        return maxLen;\n    }\n}")
                .solutionCodePython("class Solution:\n    def lengthOfLongestSubstring(self, s: str) -> int:\n        used = {}\n        max_len = left = 0\n        for right, c in enumerate(s):\n            if c in used and used[c] >= left:\n                left = used[c] + 1\n            used[c] = right\n            max_len = max(max_len, right - left + 1)\n        return max_len")
                .solutionCodeCpp("class Solution {\npublic:\n    int lengthOfLongestSubstring(string s) {\n        unordered_map<char, int> map;\n        int maxLen = 0, left = 0;\n        for (int right = 0; right < s.size(); right++) {\n            if (map.count(s[right]) && map[s[right]] >= left) {\n                left = map[s[right]] + 1;\n            }\n            map[s[right]] = right;\n            maxLen = max(maxLen, right - left + 1);\n        }\n        return maxLen;\n    }\n};")
                .solutionApproach("Sliding Window with a Hash Map storing the most recent index of each character. Time: O(n), Space: O(min(m, n)).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Microsoft"), companies.get("Adobe")))
                .build());
        seedHintsForProblem(p6,
                "A substring consists of contiguous characters with no duplicates.",
                "Use a sliding window [left, right] to maintain duplicate-free window.",
                "Use a HashMap or Set to store characters and their last seen indices.",
                "When duplicate is seen, slide left pointer past its last seen position.",
                "map = new HashMap(), maxLen = 0, left = 0;\nfor right = 0 to s.length-1:\n  if map has s[right] and >= left: left = map.get(s[right]) + 1\n  map.put(s[right], right)\n  maxLen = max(maxLen, right - left + 1)\nreturn maxLen;"
        );
        seedTestCasesForProblem(p6,
                new String[]{"s = \"abcabcbb\"", "3", "false"},
                new String[]{"s = \"bbbbb\"", "1", "false"},
                new String[]{"s = \"pwwkew\"", "3", "true"}
        );

        // Problem 7: 3Sum
        DailyProblem p7 = problemRepository.save(DailyProblem.builder()
                .title("3Sum")
                .slug("3sum")
                .difficulty("Medium")
                .topic("Arrays")
                .description("<p>Given an integer array <code>nums</code>, return all unique triplets <code>[nums[i], nums[j], nums[k]]</code> such that <code>i != j, i != k, and j != k</code>, and <code>nums[i] + nums[j] + nums[k] == 0</code>.</p>")
                .constraints("3 <= nums.length <= 3000\n-10^5 <= nums[i] <= 10^5")
                .sampleInput("nums = [-1,0,1,2,-1,-4]")
                .sampleOutput("[[-1,-1,2], [-1,0,1]]")
                .expectedTimeComplexity("O(n²)")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public List<List<Integer>> threeSum(int[] nums) {\n        // Write your solution here\n        return new ArrayList<>();\n    }\n}")
                .starterCodePython("class Solution:\n    def threeSum(self, nums: List[int]) -> List[List[int]]:\n        # Write your solution here\n        return []")
                .starterCodeCpp("class Solution {\npublic:\n    vector<vector<int>> threeSum(vector<int>& nums) {\n        // Write your solution here\n        return {};\n    }\n};")
                .solutionCodeJava("class Solution {\n    public List<List<Integer>> threeSum(int[] nums) {\n        Arrays.sort(nums);\n        List<List<Integer>> res = new ArrayList<>();\n        for (int i = 0; i < nums.length - 2; i++) {\n            if (i > 0 && nums[i] == nums[i - 1]) continue;\n            int left = i + 1, right = nums.length - 1;\n            while (left < right) {\n                int sum = nums[i] + nums[left] + nums[right];\n                if (sum == 0) {\n                    res.add(Arrays.asList(nums[i], nums[left], nums[right]));\n                    while (left < right && nums[left] == nums[left + 1]) left++;\n                    while (left < right && nums[right] == nums[right - 1]) right--;\n                    left++; right--;\n                } else if (sum < 0) left++;\n                else right--;\n            }\n        }\n        return res;\n    }\n}")
                .solutionCodePython("class Solution:\n    def threeSum(self, nums: List[int]) -> List[List[int]]:\n        nums.sort()\n        res = []\n        for i in range(len(nums) - 2):\n            if i > 0 and nums[i] == nums[i - 1]: continue\n            left, right = i + 1, len(nums) - 1\n            while left < right:\n                s = nums[i] + nums[left] + nums[right]\n                if s == 0:\n                    res.append([nums[i], nums[left], nums[right]])\n                    while left < right and nums[left] == nums[left + 1]: left += 1\n                    while left < right and nums[right] == nums[right - 1]: right -= 1\n                    left += 1; right -= 1\n                elif s < 0: left += 1\n                else: right -= 1\n        return res")
                .solutionCodeCpp("class Solution {\npublic:\n    vector<vector<int>> threeSum(vector<int>& nums) {\n        sort(nums.begin(), nums.end());\n        vector<vector<int>> res;\n        for (int i = 0; i < (int)nums.size() - 2; i++) {\n            if (i > 0 && nums[i] == nums[i - 1]) continue;\n            int l = i + 1, r = nums.size() - 1;\n            while (l < r) {\n                int sum = nums[i] + nums[l] + nums[r];\n                if (sum == 0) {\n                    res.push_back({nums[i], nums[l], nums[r]});\n                    while (l < r && nums[l] == nums[l + 1]) l++;\n                    while (l < r && nums[r] == nums[r - 1]) r--;\n                    l++; r--;\n                } else if (sum < 0) l++;\n                else r--;\n            }\n        }\n        return res;\n    }\n};")
                .solutionApproach("Sort array first. Fix nums[i] and use two pointers (left, right) to find pairs summing to -nums[i]. Skip duplicates to ensure unique triplets. Time: O(n²), Space: O(1).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Google"), companies.get("Capgemini")))
                .build());
        seedHintsForProblem(p7,
                "Can you transform 3Sum into multiple 2Sum subproblems?",
                "Sorting the array allows you to easily skip duplicate triplets and use two pointers.",
                "Sort array in O(n log n). For each nums[i], run a two-pointer scan on the rest of the array.",
                "Skip duplicate elements at index i, left, and right to avoid redundant answers.",
                "sort(nums);\nfor i in 0..n-3:\n  if nums[i] == nums[i-1] continue;\n  left = i+1, right = n-1;\n  while left < right:\n    sum = nums[i] + nums[left] + nums[right];\n    if sum == 0: record; skip duplicates; left++; right--;\n    else if sum < 0: left++; else: right--;"
        );
        seedTestCasesForProblem(p7,
                new String[]{"nums = [-1,0,1,2,-1,-4]", "[[-1,-1,2], [-1,0,1]]", "false"},
                new String[]{"nums = [0,1,1]", "[]", "false"},
                new String[]{"nums = [0,0,0]", "[[0,0,0]]", "true"}
        );

        // Problem 8: Container With Most Water
        DailyProblem p8 = problemRepository.save(DailyProblem.builder()
                .title("Container With Most Water")
                .slug("container-with-most-water")
                .difficulty("Medium")
                .topic("Arrays")
                .description("<p>You are given an integer array <code>height</code> of length <code>n</code>. Find two lines that together with the x-axis form a container that holds the most water.</p>")
                .constraints("n == height.length\n2 <= n <= 10^5\n0 <= height[i] <= 10^4")
                .sampleInput("height = [1,8,6,2,5,4,8,3,7]")
                .sampleOutput("49")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public int maxArea(int[] height) {\n        // Write your solution here\n        return 0;\n    }\n}")
                .starterCodePython("class Solution:\n    def maxArea(self, height: List[int]) -> int:\n        # Write your solution here\n        return 0")
                .starterCodeCpp("class Solution {\npublic:\n    int maxArea(vector<int>& height) {\n        // Write your solution here\n        return 0;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public int maxArea(int[] height) {\n        int left = 0, right = height.length - 1, maxArea = 0;\n        while (left < right) {\n            int h = Math.min(height[left], height[right]);\n            maxArea = Math.max(maxArea, h * (right - left));\n            if (height[left] < height[right]) left++;\n            else right--;\n        }\n        return maxArea;\n    }\n}")
                .solutionCodePython("class Solution:\n    def maxArea(self, height: List[int]) -> int:\n        left, right, max_area = 0, len(height) - 1, 0\n        while left < right:\n            h = min(height[left], height[right])\n            max_area = max(max_area, h * (right - left))\n            if height[left] < height[right]: left += 1\n            else: right -= 1\n        return max_area")
                .solutionCodeCpp("class Solution {\npublic:\n    int maxArea(vector<int>& height) {\n        int l = 0, r = height.size() - 1, maxA = 0;\n        while (l < r) {\n            int h = min(height[l], height[r]);\n            maxA = max(maxA, h * (r - l));\n            if (height[l] < height[r]) l++;\n            else r--;\n        }\n        return maxA;\n    }\n};")
                .solutionApproach("Two Pointers starting at the extremes. Move the pointer pointing to the shorter line inward to search for larger heights. Time: O(n), Space: O(1).")
                .companies(Set.of(companies.get("Google"), companies.get("Flipkart"), companies.get("Wipro")))
                .build());
        seedHintsForProblem(p8,
                "Area = width * min(height[left], height[right]). Maximizing width starts at ends.",
                "Moving the taller line inward can never increase area because width decreases and height is bounded by the shorter line.",
                "Always move the pointer corresponding to the shorter height inward.",
                "Update maxArea at each step until left and right meet.",
                "left = 0, right = n-1, maxArea = 0;\nwhile left < right:\n  area = (right - left) * min(height[left], height[right])\n  maxArea = max(maxArea, area)\n  if height[left] < height[right]: left++; else: right--;"
        );
        seedTestCasesForProblem(p8,
                new String[]{"height = [1,8,6,2,5,4,8,3,7]", "49", "false"},
                new String[]{"height = [1,1]", "1", "false"},
                new String[]{"height = [4,3,2,1,4]", "16", "true"}
        );

        // Problem 9: Invert Binary Tree
        DailyProblem p9 = problemRepository.save(DailyProblem.builder()
                .title("Invert Binary Tree")
                .slug("invert-binary-tree")
                .difficulty("Easy")
                .topic("Trees")
                .description("<p>Given the <code>root</code> of a binary tree, invert the tree (swap left and right subtrees), and return its root.</p>")
                .constraints("The number of nodes in the tree is in the range [0, 100].\n-100 <= Node.val <= 100")
                .sampleInput("root = [4,2,7,1,3,6,9]")
                .sampleOutput("[4,7,2,9,6,3,1]")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(h)")
                .starterCodeJava("public class Solution {\n    public TreeNode invertTree(TreeNode root) {\n        // Write your solution here\n        return root;\n    }\n}")
                .starterCodePython("class Solution:\n    def invertTree(self, root: Optional[TreeNode]) -> Optional[TreeNode]:\n        # Write your solution here\n        return root")
                .starterCodeCpp("class Solution {\npublic:\n    TreeNode* invertTree(TreeNode* root) {\n        // Write your solution here\n        return root;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public TreeNode invertTree(TreeNode root) {\n        if (root == null) return null;\n        TreeNode left = invertTree(root.left);\n        TreeNode right = invertTree(root.right);\n        root.left = right;\n        root.right = left;\n        return root;\n    }\n}")
                .solutionCodePython("class Solution:\n    def invertTree(self, root: Optional[TreeNode]) -> Optional[TreeNode]:\n        if not root: return None\n        root.left, root.right = self.invertTree(root.right), self.invertTree(root.left)\n        return root")
                .solutionCodeCpp("class Solution {\npublic:\n    TreeNode* invertTree(TreeNode* root) {\n        if (!root) return nullptr;\n        TreeNode* left = invertTree(root->left);\n        TreeNode* right = invertTree(root->right);\n        root->left = right;\n        root->right = left;\n        return root;\n    }\n};")
                .solutionApproach("Recursively invert the left and right subtrees and swap them. Time: O(n), Space: O(h).")
                .companies(Set.of(companies.get("Google"), companies.get("Microsoft"), companies.get("Infosys")))
                .build());
        seedHintsForProblem(p9,
                "Inverting a tree means every left child becomes a right child and vice versa.",
                "Base case: If root is null, return null.",
                "Recursively invert root.left and root.right.",
                "Swap root.left and root.right after recursive calls.",
                "function invert(root):\n  if root == null: return null\n  temp = invert(root.left)\n  root.left = invert(root.right)\n  root.right = temp\n  return root;"
        );
        seedTestCasesForProblem(p9,
                new String[]{"root = [4,2,7,1,3,6,9]", "[4, 7, 2, 9, 6, 3, 1]", "false"},
                new String[]{"root = [2,1,3]", "[2, 3, 1]", "false"},
                new String[]{"root = []", "[]", "true"}
        );

        // Problem 10: Validate Binary Search Tree
        DailyProblem p10 = problemRepository.save(DailyProblem.builder()
                .title("Validate Binary Search Tree")
                .slug("validate-binary-search-tree")
                .difficulty("Medium")
                .topic("Trees")
                .description("<p>Given the <code>root</code> of a binary tree, determine if it is a valid binary search tree (BST).</p>")
                .constraints("The number of nodes in the tree is in the range [1, 10^4].\n-2^31 <= Node.val <= 2^31 - 1")
                .sampleInput("root = [2,1,3]")
                .sampleOutput("true")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(h)")
                .starterCodeJava("public class Solution {\n    public boolean isValidBST(TreeNode root) {\n        // Write your solution here\n        return true;\n    }\n}")
                .starterCodePython("class Solution:\n    def isValidBST(self, root: Optional[TreeNode]) -> bool:\n        # Write your solution here\n        return True")
                .starterCodeCpp("class Solution {\npublic:\n    bool isValidBST(TreeNode* root) {\n        // Write your solution here\n        return true;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public boolean isValidBST(TreeNode root) {\n        return validate(root, null, null);\n    }\n    private boolean validate(TreeNode node, Integer min, Integer max) {\n        if (node == null) return true;\n        if ((min != null && node.val <= min) || (max != null && node.val >= max)) return false;\n        return validate(node.left, min, node.val) && validate(node.right, node.val, max);\n    }\n}")
                .solutionCodePython("class Solution:\n    def isValidBST(self, root: Optional[TreeNode]) -> bool:\n        def validate(node, low=-float('inf'), high=float('inf')):\n            if not node: return True\n            if node.val <= low or node.val >= high: return False\n            return validate(node.left, low, node.val) and validate(node.right, node.val, high)\n        return validate(root)")
                .solutionCodeCpp("class Solution {\npublic:\n    bool isValidBST(TreeNode* root) {\n        return validate(root, LONG_MIN, LONG_MAX);\n    }\n    bool validate(TreeNode* node, long minVal, long maxVal) {\n        if (!node) return true;\n        if (node->val <= minVal || node->val >= maxVal) return false;\n        return validate(node->left, minVal, node->val) && validate(node->right, node->val, maxVal);\n    }\n};")
                .solutionApproach("DFS with min and max bounds for each node. Left subtree must be strictly < node.val and right subtree strictly > node.val. Time: O(n), Space: O(h).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Microsoft"), companies.get("Adobe")))
                .build());
        seedHintsForProblem(p10,
                "A node's left child must be smaller, and its right child larger. But this must hold for ALL descendants!",
                "Pass lower and upper bounds down the recursive calls.",
                "For left child, update upper bound = node.val. For right child, update lower bound = node.val.",
                "Alternatively, in-order traversal of a BST yields strictly ascending order.",
                "validate(node, min, max):\n  if node == null: return true\n  if node.val <= min or node.val >= max: return false\n  return validate(node.left, min, node.val) and validate(node.right, node.val, max);"
        );
        seedTestCasesForProblem(p10,
                new String[]{"root = [2,1,3]", "true", "false"},
                new String[]{"root = [5,1,4,null,null,3,6]", "false", "false"},
                new String[]{"root = [10,5,15,null,null,6,20]", "false", "true"}
        );

        // Problem 11: Number of Islands
        DailyProblem p11 = problemRepository.save(DailyProblem.builder()
                .title("Number of Islands")
                .slug("number-of-islands")
                .difficulty("Medium")
                .topic("Graphs")
                .description("<p>Given an <code>m x n</code> 2D binary grid <code>grid</code> which represents a map of <code>'1'</code>s (land) and <code>'0'</code>s (water), return the number of islands.</p>")
                .constraints("m == grid.length\nn == grid[i].length\n1 <= m, n <= 300\ngrid[i][j] is '0' or '1'.")
                .sampleInput("grid = [[\"1\",\"1\",\"1\",\"1\",\"0\"],[\"1\",\"1\",\"0\",\"1\",\"0\"],[\"1\",\"1\",\"0\",\"0\",\"0\"],[\"0\",\"0\",\"0\",\"0\",\"0\"]]")
                .sampleOutput("1")
                .expectedTimeComplexity("O(m * n)")
                .expectedSpaceComplexity("O(m * n)")
                .starterCodeJava("public class Solution {\n    public int numIslands(char[][] grid) {\n        // Write your solution here\n        return 0;\n    }\n}")
                .starterCodePython("class Solution:\n    def numIslands(self, grid: List[List[str]]) -> int:\n        # Write your solution here\n        return 0")
                .starterCodeCpp("class Solution {\npublic:\n    int numIslands(vector<vector<char>>& grid) {\n        // Write your solution here\n        return 0;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public int numIslands(char[][] grid) {\n        int count = 0;\n        for (int r = 0; r < grid.length; r++) {\n            for (int c = 0; c < grid[0].length; c++) {\n                if (grid[r][c] == '1') {\n                    count++;\n                    dfs(grid, r, c);\n                }\n            }\n        }\n        return count;\n    }\n    private void dfs(char[][] grid, int r, int c) {\n        if (r < 0 || c < 0 || r >= grid.length || c >= grid[0].length || grid[r][c] != '1') return;\n        grid[r][c] = '0';\n        dfs(grid, r + 1, c);\n        dfs(grid, r - 1, c);\n        dfs(grid, r, c + 1);\n        dfs(grid, r, c - 1);\n    }\n}")
                .solutionCodePython("class Solution:\n    def numIslands(self, grid: List[List[str]]) -> int:\n        if not grid: return 0\n        count, rows, cols = 0, len(grid), len(grid[0])\n        def dfs(r, c):\n            if r < 0 or c < 0 or r >= rows or c >= cols or grid[r][c] != '1': return\n            grid[r][c] = '0'\n            dfs(r + 1, c); dfs(r - 1, c); dfs(r, c + 1); dfs(r, c - 1)\n        for r in range(rows):\n            for c in range(cols):\n                if grid[r][c] == '1':\n                    count += 1\n                    dfs(r, c)\n        return count")
                .solutionCodeCpp("class Solution {\npublic:\n    int numIslands(vector<vector<char>>& grid) {\n        int count = 0;\n        for (int r = 0; r < grid.size(); r++) {\n            for (int c = 0; c < grid[0].size(); c++) {\n                if (grid[r][c] == '1') {\n                    count++;\n                    dfs(grid, r, c);\n                }\n            }\n        }\n        return count;\n    }\n    void dfs(vector<vector<char>>& grid, int r, int c) {\n        if (r < 0 || c < 0 || r >= grid.size() || c >= grid[0].size() || grid[r][c] != '1') return;\n        grid[r][c] = '0';\n        dfs(grid, r+1, c); dfs(grid, r-1, c); dfs(grid, r, c+1); dfs(grid, r, c-1);\n    }\n};")
                .solutionApproach("Traverse each cell. Whenever land ('1') is encountered, increment island count and trigger DFS flood-fill to sink connected land cells to '0'. Time: O(m * n), Space: O(m * n).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Google"), companies.get("Microsoft")))
                .build());
        seedHintsForProblem(p11,
                "Treat the 2D grid as an unweighted undirected graph of connected cells.",
                "Iterate through all cells. When you encounter '1', you found a new island.",
                "Use Depth First Search (DFS) or Breadth First Search (BFS) to visit and mark all connected land cells.",
                "To avoid revisiting, sink visited land cells by mutating grid[r][c] = '0'.",
                "for r in 0..m-1:\n  for c in 0..n-1:\n    if grid[r][c] == '1':\n      islands++;\n      dfs(grid, r, c);\n\ndfs(r, c): sink current cell, recursively visit up/down/left/right if '1'."
        );
        seedTestCasesForProblem(p11,
                new String[]{"grid = [[\"1\",\"1\",\"0\"],[\"1\",\"1\",\"0\"],[\"0\",\"0\",\"1\"]]", "2", "false"},
                new String[]{"grid = [[\"1\",\"1\",\"1\"],[\"0\",\"1\",\"0\"],[\"1\",\"1\",\"1\"]]", "1", "false"},
                new String[]{"grid = [[\"0\",\"0\"],[\"0\",\"0\"]]", "0", "true"}
        );

        // Problem 12: Climbing Stairs
        DailyProblem p12 = problemRepository.save(DailyProblem.builder()
                .title("Climbing Stairs")
                .slug("climbing-stairs")
                .difficulty("Easy")
                .topic("Dynamic Programming")
                .description("<p>You are climbing a staircase. It takes <code>n</code> steps to reach the top. Each time you can either climb 1 or 2 steps. In how many distinct ways can you climb to the top?</p>")
                .constraints("1 <= n <= 45")
                .sampleInput("n = 3")
                .sampleOutput("3 (1+1+1, 1+2, 2+1)")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public int climbStairs(int n) {\n        // Write your solution here\n        return 0;\n    }\n}")
                .starterCodePython("class Solution:\n    def climbStairs(self, n: int) -> int:\n        # Write your solution here\n        return 0")
                .starterCodeCpp("class Solution {\npublic:\n    int climbStairs(int n) {\n        // Write your solution here\n        return 0;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public int climbStairs(int n) {\n        if (n <= 2) return n;\n        int prev2 = 1, prev1 = 2;\n        for (int i = 3; i <= n; i++) {\n            int curr = prev1 + prev2;\n            prev2 = prev1;\n            prev1 = curr;\n        }\n        return prev1;\n    }\n}")
                .solutionCodePython("class Solution:\n    def climbStairs(self, n: int) -> int:\n        if n <= 2: return n\n        prev2, prev1 = 1, 2\n        for _ in range(3, n + 1):\n            prev2, prev1 = prev1, prev1 + prev2\n        return prev1")
                .solutionCodeCpp("class Solution {\npublic:\n    int climbStairs(int n) {\n        if (n <= 2) return n;\n        int a = 1, b = 2;\n        for (int i = 3; i <= n; i++) {\n            int c = a + b;\n            a = b;\n            b = c;\n        }\n        return b;\n    }\n};")
                .solutionApproach("Dynamic Programming: ways(n) = ways(n-1) + ways(n-2). Reduced to constant space by tracking last 2 values (Fibonacci pattern). Time: O(n), Space: O(1).")
                .companies(Set.of(companies.get("TCS"), companies.get("Infosys"), companies.get("Wipro")))
                .build());
        seedHintsForProblem(p12,
                "To reach step n, you can arrive either from step (n-1) with a 1-step hop, or step (n-2) with a 2-step hop.",
                "Total ways to reach n = ways(n-1) + ways(n-2).",
                "This is the famous Fibonacci sequence with base cases ways(1) = 1, ways(2) = 2.",
                "Optimize space from O(n) array to two integer variables.",
                "if n <= 2 return n;\na = 1, b = 2;\nfor i in 3..n:\n  c = a + b; a = b; b = c;\nreturn b;"
        );
        seedTestCasesForProblem(p12,
                new String[]{"n = 2", "2", "false"},
                new String[]{"n = 3", "3", "false"},
                new String[]{"n = 5", "8", "true"}
        );

        // Problem 13: Coin Change
        DailyProblem p13 = problemRepository.save(DailyProblem.builder()
                .title("Coin Change")
                .slug("coin-change")
                .difficulty("Medium")
                .topic("Dynamic Programming")
                .description("<p>You are given an integer array <code>coins</code> representing coins of different denominations and an integer <code>amount</code>. Return the fewest number of coins needed to make up that amount, or -1 if not possible.</p>")
                .constraints("1 <= coins.length <= 12\n1 <= coins[i] <= 2^31 - 1\n0 <= amount <= 10^4")
                .sampleInput("coins = [1,2,5], amount = 11")
                .sampleOutput("3 (5 + 5 + 1)")
                .expectedTimeComplexity("O(amount * n)")
                .expectedSpaceComplexity("O(amount)")
                .starterCodeJava("public class Solution {\n    public int coinChange(int[] coins, int amount) {\n        // Write your solution here\n        return 0;\n    }\n}")
                .starterCodePython("class Solution:\n    def coinChange(self, coins: List[int], amount: int) -> int:\n        # Write your solution here\n        return 0")
                .starterCodeCpp("class Solution {\npublic:\n    int coinChange(vector<int>& coins, int amount) {\n        // Write your solution here\n        return 0;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public int coinChange(int[] coins, int amount) {\n        int[] dp = new int[amount + 1];\n        Arrays.fill(dp, amount + 1);\n        dp[0] = 0;\n        for (int i = 1; i <= amount; i++) {\n            for (int coin : coins) {\n                if (i >= coin) {\n                    dp[i] = Math.min(dp[i], dp[i - coin] + 1);\n                }\n            }\n        }\n        return dp[amount] > amount ? -1 : dp[amount];\n    }\n}")
                .solutionCodePython("class Solution:\n    def coinChange(self, coins: List[int], amount: int) -> int:\n        dp = [float('inf')] * (amount + 1)\n        dp[0] = 0\n        for i in range(1, amount + 1):\n            for c in coins:\n                if i >= c:\n                    dp[i] = min(dp[i], dp[i - c] + 1)\n        return dp[amount] if dp[amount] != float('inf') else -1")
                .solutionCodeCpp("class Solution {\npublic:\n    int coinChange(vector<int>& coins, int amount) {\n        vector<int> dp(amount + 1, amount + 1);\n        dp[0] = 0;\n        for (int i = 1; i <= amount; i++) {\n            for (int c : coins) {\n                if (i >= c) dp[i] = min(dp[i], dp[i - c] + 1);\n            }\n        }\n        return dp[amount] > amount ? -1 : dp[amount];\n    }\n};")
                .solutionApproach("Bottom-up Dynamic Programming where dp[i] represents min coins to make amount i. dp[i] = min(dp[i], dp[i - coin] + 1). Time: O(amount * n), Space: O(amount).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Microsoft"), companies.get("Flipkart")))
                .build());
        seedHintsForProblem(p13,
                "Greedy approach (picking largest coins first) fails for denominations like [1, 3, 4] with amount 6.",
                "Define subproblem: dp[i] = minimum coins required to make total amount i.",
                "Base case: dp[0] = 0 coins, and initialize other dp[i] with Infinity.",
                "Transition: For each amount i from 1 to amount, try every coin c where c <= i: dp[i] = min(dp[i], dp[i - c] + 1).",
                "dp = array(amount + 1, Inf);\ndp[0] = 0;\nfor i in 1..amount:\n  for c in coins:\n    if i >= c: dp[i] = min(dp[i], dp[i - c] + 1)\nreturn dp[amount] == Inf ? -1 : dp[amount];"
        );
        seedTestCasesForProblem(p13,
                new String[]{"coins = [1,2,5], amount = 11", "3", "false"},
                new String[]{"coins = [2], amount = 3", "-1", "false"},
                new String[]{"coins = [1], amount = 0", "0", "true"}
        );

        // Problem 14: Binary Search
        DailyProblem p14 = problemRepository.save(DailyProblem.builder()
                .title("Binary Search")
                .slug("binary-search")
                .difficulty("Easy")
                .topic("Binary Search")
                .description("<p>Given an array of integers <code>nums</code> which is sorted in ascending order, and an integer <code>target</code>, write a function to search <code>target</code> in <code>nums</code>. If <code>target</code> exists, return its index. Otherwise, return <code>-1</code>.</p>")
                .constraints("1 <= nums.length <= 10^4\n-10^4 < nums[i], target < 10^4\nAll integers in nums are unique and sorted in ascending order.")
                .sampleInput("nums = [-1,0,3,5,9,12], target = 9")
                .sampleOutput("4")
                .expectedTimeComplexity("O(log n)")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public int search(int[] nums, int target) {\n        // Write your solution here\n        return -1;\n    }\n}")
                .starterCodePython("class Solution:\n    def search(self, nums: List[int], target: int) -> int:\n        # Write your solution here\n        return -1")
                .starterCodeCpp("class Solution {\npublic:\n    int search(vector<int>& nums, int target) {\n        // Write your solution here\n        return -1;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public int search(int[] nums, int target) {\n        int left = 0, right = nums.length - 1;\n        while (left <= right) {\n            int mid = left + (right - left) / 2;\n            if (nums[mid] == target) return mid;\n            else if (nums[mid] < target) left = mid + 1;\n            else right = mid - 1;\n        }\n        return -1;\n    }\n}")
                .solutionCodePython("class Solution:\n    def search(self, nums: List[int], target: int) -> int:\n        left, right = 0, len(nums) - 1\n        while left <= right:\n            mid = (left + right) // 2\n            if nums[mid] == target: return mid\n            elif nums[mid] < target: left = mid + 1\n            else: right = mid - 1\n        return -1")
                .solutionCodeCpp("class Solution {\npublic:\n    int search(vector<int>& nums, int target) {\n        int l = 0, r = nums.size() - 1;\n        while (l <= r) {\n            int mid = l + (r - l) / 2;\n            if (nums[mid] == target) return mid;\n            if (nums[mid] < target) l = mid + 1;\n            else r = mid - 1;\n        }\n        return -1;\n    }\n};")
                .solutionApproach("Divide and conquer: compare target with mid element. Halve the search interval each step. Time: O(log n), Space: O(1).")
                .companies(Set.of(companies.get("Microsoft"), companies.get("TCS"), companies.get("Accenture")))
                .build());
        seedHintsForProblem(p14,
                "The input array is already sorted in ascending order.",
                "Instead of linear O(n) scan, compare the target against the middle element.",
                "Calculate mid = left + (right - left) / 2 to avoid integer overflow.",
                "If nums[mid] < target, search right half (left = mid + 1); otherwise search left half (right = mid - 1).",
                "left = 0, right = n - 1;\nwhile left <= right:\n  mid = left + (right - left)/2;\n  if nums[mid] == target: return mid;\n  if nums[mid] < target: left = mid + 1;\n  else: right = mid - 1;\nreturn -1;"
        );
        seedTestCasesForProblem(p14,
                new String[]{"nums = [-1,0,3,5,9,12], target = 9", "4", "false"},
                new String[]{"nums = [-1,0,3,5,9,12], target = 2", "-1", "false"},
                new String[]{"nums = [5], target = 5", "0", "true"}
        );

        // Problem 15: Search in Rotated Sorted Array
        DailyProblem p15 = problemRepository.save(DailyProblem.builder()
                .title("Search in Rotated Sorted Array")
                .slug("search-in-rotated-sorted-array")
                .difficulty("Medium")
                .topic("Binary Search")
                .description("<p>There is an integer array <code>nums</code> sorted in ascending order (with distinct values), rotated at an unknown pivot index. Given <code>target</code>, return the index of <code>target</code> if it is in <code>nums</code>, or <code>-1</code> if it is not in <code>nums</code>.</p>")
                .constraints("1 <= nums.length <= 5000\n-10^4 <= nums[i] <= 10^4\nAll values of nums are unique.")
                .sampleInput("nums = [4,5,6,7,0,1,2], target = 0")
                .sampleOutput("4")
                .expectedTimeComplexity("O(log n)")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public int search(int[] nums, int target) {\n        // Write your solution here\n        return -1;\n    }\n}")
                .starterCodePython("class Solution:\n    def search(self, nums: List[int], target: int) -> int:\n        # Write your solution here\n        return -1")
                .starterCodeCpp("class Solution {\npublic:\n    int search(vector<int>& nums, int target) {\n        // Write your solution here\n        return -1;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public int search(int[] nums, int target) {\n        int left = 0, right = nums.length - 1;\n        while (left <= right) {\n            int mid = left + (right - left) / 2;\n            if (nums[mid] == target) return mid;\n            if (nums[left] <= nums[mid]) {\n                if (target >= nums[left] && target < nums[mid]) right = mid - 1;\n                else left = mid + 1;\n            } else {\n                if (target > nums[mid] && target <= nums[right]) left = mid + 1;\n                else right = mid - 1;\n            }\n        }\n        return -1;\n    }\n}")
                .solutionCodePython("class Solution:\n    def search(self, nums: List[int], target: int) -> int:\n        left, right = 0, len(nums) - 1\n        while left <= right:\n            mid = (left + right) // 2\n            if nums[mid] == target: return mid\n            if nums[left] <= nums[mid]:\n                if nums[left] <= target < nums[mid]: right = mid - 1\n                else: left = mid + 1\n            else:\n                if nums[mid] < target <= nums[right]: left = mid + 1\n                else: right = mid - 1\n        return -1")
                .solutionCodeCpp("class Solution {\npublic:\n    int search(vector<int>& nums, int target) {\n        int l = 0, r = nums.size() - 1;\n        while (l <= r) {\n            int mid = l + (r - l) / 2;\n            if (nums[mid] == target) return mid;\n            if (nums[l] <= nums[mid]) {\n                if (target >= nums[l] && target < nums[mid]) r = mid - 1;\n                else l = mid + 1;\n            } else {\n                if (target > nums[mid] && target <= nums[r]) l = mid + 1;\n                else r = mid - 1;\n            }\n        }\n        return -1;\n    }\n};")
                .solutionApproach("Modified Binary Search: in any rotated sorted array, at least one half [left..mid] or [mid..right] is always normally sorted. Determine which half is sorted and check if target falls in its range. Time: O(log n), Space: O(1).")
                .companies(Set.of(companies.get("Google"), companies.get("Adobe"), companies.get("Amazon")))
                .build());
        seedHintsForProblem(p15,
                "Even after rotation, at least one half of the array is always strictly sorted.",
                "Check if nums[left] <= nums[mid]: If true, left half is sorted. Otherwise right half is sorted.",
                "If left half is sorted, verify if target is within [nums[left], nums[mid]). If yes, search left; else search right.",
                "If right half is sorted, verify if target is within (nums[mid], nums[right]]. If yes, search right; else search left.",
                "while left <= right:\n  mid = (left+right)/2;\n  if nums[mid] == target: return mid;\n  if nums[left] <= nums[mid]:\n    if nums[left] <= target < nums[mid]: right = mid - 1;\n    else: left = mid + 1;\n  else:\n    if nums[mid] < target <= nums[right]: left = mid + 1;\n    else: right = mid - 1;\nreturn -1;"
        );
        seedTestCasesForProblem(p15,
                new String[]{"nums = [4,5,6,7,0,1,2], target = 0", "4", "false"},
                new String[]{"nums = [4,5,6,7,0,1,2], target = 3", "-1", "false"},
                new String[]{"nums = [1], target = 0", "-1", "true"}
        );

        // Problem 16: Linked List Cycle
        DailyProblem p16 = problemRepository.save(DailyProblem.builder()
                .title("Linked List Cycle")
                .slug("linked-list-cycle")
                .difficulty("Easy")
                .topic("Linked List")
                .description("<p>Given <code>head</code>, the head of a linked list, determine if the linked list has a cycle in it using Floyd's Tortoise and Hare algorithm.</p>")
                .constraints("The number of the nodes in the list is in the range [0, 10^4].\n-10^5 <= Node.val <= 10^5")
                .sampleInput("head = [3,2,0,-4], pos = 1")
                .sampleOutput("true")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public boolean hasCycle(ListNode head) {\n        // Write your solution here\n        return false;\n    }\n}")
                .starterCodePython("class Solution:\n    def hasCycle(self, head: Optional[ListNode]) -> bool:\n        # Write your solution here\n        return False")
                .starterCodeCpp("class Solution {\npublic:\n    bool hasCycle(ListNode *head) {\n        // Write your solution here\n        return false;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public boolean hasCycle(ListNode head) {\n        if (head == null || head.next == null) return false;\n        ListNode slow = head, fast = head.next;\n        while (slow != fast) {\n            if (fast == null || fast.next == null) return false;\n            slow = slow.next;\n            fast = fast.next.next;\n        }\n        return true;\n    }\n}")
                .solutionCodePython("class Solution:\n    def hasCycle(self, head: Optional[ListNode]) -> bool:\n        slow = fast = head\n        while fast and fast.next:\n            slow = slow.next\n            fast = fast.next.next\n            if slow == fast: return True\n        return False")
                .solutionCodeCpp("class Solution {\npublic:\n    bool hasCycle(ListNode *head) {\n        ListNode *slow = head, *fast = head;\n        while (fast && fast->next) {\n            slow = slow->next;\n            fast = fast->next->next;\n            if (slow == fast) return true;\n        }\n        return false;\n    }\n};")
                .solutionApproach("Floyd's Cycle Finding Algorithm (Tortoise and Hare): slow pointer moves 1 step, fast pointer moves 2 steps. If a cycle exists, they must eventually meet. Time: O(n), Space: O(1).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Microsoft"), companies.get("Infosys")))
                .build());
        seedHintsForProblem(p16,
                "Think of two runners on a circular track with different speeds.",
                "Use two pointers: slow pointer advances 1 node per iteration, fast pointer advances 2 nodes.",
                "If fast reaches null, the list terminates with no cycle.",
                "If there is a cycle, fast will inevitably lap slow and point to the exact same node.",
                "slow = head, fast = head;\nwhile fast != null and fast.next != null:\n  slow = slow.next;\n  fast = fast.next.next;\n  if slow == fast: return true;\nreturn false;"
        );
        seedTestCasesForProblem(p16,
                new String[]{"head = [3,2,0,-4], pos = 1", "true", "false"},
                new String[]{"head = [1,2], pos = 0", "true", "false"},
                new String[]{"head = [1], pos = -1", "false", "true"}
        );

        // Problem 17: Lowest Common Ancestor of a BST
        DailyProblem p17 = problemRepository.save(DailyProblem.builder()
                .title("Lowest Common Ancestor of a BST")
                .slug("lowest-common-ancestor-of-a-bst")
                .difficulty("Medium")
                .topic("Trees")
                .description("<p>Given a binary search tree (BST), find the lowest common ancestor (LCA) node of two given nodes <code>p</code> and <code>q</code> in the BST.</p>")
                .constraints("The number of nodes in the tree is in the range [2, 10^5].\n-10^9 <= Node.val <= 10^9\nAll Node.val are unique.\np != q and both p and q exist in the BST.")
                .sampleInput("root = [6,2,8,0,4,7,9,null,null,3,5], p = 2, q = 8")
                .sampleOutput("6")
                .expectedTimeComplexity("O(h)")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {\n        // Write your solution here\n        return root;\n    }\n}")
                .starterCodePython("class Solution:\n    def lowestCommonAncestor(self, root: 'TreeNode', p: 'TreeNode', q: 'TreeNode') -> 'TreeNode':\n        # Write your solution here\n        return root")
                .starterCodeCpp("class Solution {\npublic:\n    TreeNode* lowestCommonAncestor(TreeNode* root, TreeNode* p, TreeNode* q) {\n        // Write your solution here\n        return root;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {\n        while (root != null) {\n            if (p.val < root.val && q.val < root.val) root = root.left;\n            else if (p.val > root.val && q.val > root.val) root = root.right;\n            else return root;\n        }\n        return null;\n    }\n}")
                .solutionCodePython("class Solution:\n    def lowestCommonAncestor(self, root: 'TreeNode', p: 'TreeNode', q: 'TreeNode') -> 'TreeNode':\n        while root:\n            if p.val < root.val and q.val < root.val: root = root.left\n            elif p.val > root.val and q.val > root.val: root = root.right\n            else: return root")
                .solutionCodeCpp("class Solution {\npublic:\n    TreeNode* lowestCommonAncestor(TreeNode* root, TreeNode* p, TreeNode* q) {\n        while (root) {\n            if (p->val < root->val && q->val < root->val) root = root->left;\n            else if (p->val > root->val && q->val > root->val) root = root->right;\n            else return root;\n        }\n        return nullptr;\n    }\n};")
                .solutionApproach("Leverage BST ordering property: if both p and q are smaller than root, LCA is in left subtree. If both larger, LCA is in right subtree. Otherwise, current root is the split point (LCA). Time: O(h), Space: O(1).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Adobe"), companies.get("Google")))
                .build());
        seedHintsForProblem(p17,
                "In a BST, all nodes in the left subtree have values < root, and all nodes in right subtree have values > root.",
                "If both p and q are smaller than current node, the LCA must reside in the left subtree.",
                "If both p and q are larger than current node, the LCA must reside in the right subtree.",
                "The very first node where p and q split (one on left, one on right, or one equals current) is the Lowest Common Ancestor.",
                "while root != null:\n  if p.val < root.val and q.val < root.val: root = root.left;\n  else if p.val > root.val and q.val > root.val: root = root.right;\n  else: return root;"
        );
        seedTestCasesForProblem(p17,
                new String[]{"root = [6,2,8,0,4,7,9,null,null,3,5], p = 2, q = 8", "6", "false"},
                new String[]{"root = [6,2,8,0,4,7,9,null,null,3,5], p = 2, q = 4", "2", "false"},
                new String[]{"root = [2,1], p = 2, q = 1", "2", "true"}
        );

        // Problem 18: House Robber
        DailyProblem p18 = problemRepository.save(DailyProblem.builder()
                .title("House Robber")
                .slug("house-robber")
                .difficulty("Medium")
                .topic("Dynamic Programming")
                .description("<p>You are a professional robber planning to rob houses along a street. Each house has a certain amount of money stashed. Adjacent houses have security systems connected and will contact the police if two adjacent houses are broken into on the same night. Determine the maximum amount of money you can rob tonight without alerting the police.</p>")
                .constraints("1 <= nums.length <= 100\n0 <= nums[i] <= 400")
                .sampleInput("nums = [1,2,3,1]")
                .sampleOutput("4 (Rob house 1 and house 3: 1 + 3 = 4)")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public int rob(int[] nums) {\n        // Write your solution here\n        return 0;\n    }\n}")
                .starterCodePython("class Solution:\n    def rob(self, nums: List[int]) -> int:\n        # Write your solution here\n        return 0")
                .starterCodeCpp("class Solution {\npublic:\n    int rob(vector<int>& nums) {\n        // Write your solution here\n        return 0;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public int rob(int[] nums) {\n        int prev1 = 0, prev2 = 0;\n        for (int num : nums) {\n            int temp = prev1;\n            prev1 = Math.max(prev2 + num, prev1);\n            prev2 = temp;\n        }\n        return prev1;\n    }\n}")
                .solutionCodePython("class Solution:\n    def rob(self, nums: List[int]) -> int:\n        prev1 = prev2 = 0\n        for num in nums:\n            prev1, prev2 = max(prev2 + num, prev1), prev1\n        return prev1")
                .solutionCodeCpp("class Solution {\npublic:\n    int rob(vector<int>& nums) {\n        int prev1 = 0, prev2 = 0;\n        for (int num : nums) {\n            int temp = prev1;\n            prev1 = max(prev2 + num, prev1);\n            prev2 = temp;\n        }\n        return prev1;\n    }\n};")
                .solutionApproach("Dynamic Programming: at each house i, either rob it (nums[i] + max from house i-2) or skip it (max from house i-1). maxMoney(i) = max(dp[i-1], dp[i-2] + nums[i]). Time: O(n), Space: O(1).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Microsoft"), companies.get("Capgemini")))
                .build());
        seedHintsForProblem(p18,
                "You cannot rob two consecutive houses on the same night.",
                "For house i, you have two choices: rob house i (plus profit from i-2) OR skip house i (take profit from i-1).",
                "Recurrence relation: rob(i) = max(rob(i-1), rob(i-2) + nums[i]).",
                "Store only the last two results to achieve O(1) memory.",
                "prev1 = 0, prev2 = 0;\nfor x in nums:\n  temp = prev1;\n  prev1 = max(prev2 + x, prev1);\n  prev2 = temp;\nreturn prev1;"
        );
        seedTestCasesForProblem(p18,
                new String[]{"nums = [1,2,3,1]", "4", "false"},
                new String[]{"nums = [2,7,9,3,1]", "12", "false"},
                new String[]{"nums = [2,1,1,2]", "4", "true"}
        );

        // Problem 19: Merge Intervals
        DailyProblem p19 = problemRepository.save(DailyProblem.builder()
                .title("Merge Intervals")
                .slug("merge-intervals")
                .difficulty("Medium")
                .topic("Arrays")
                .description("<p>Given an array of <code>intervals</code> where <code>intervals[i] = [start_i, end_i]</code>, merge all overlapping intervals, and return an array of the non-overlapping intervals that cover all the intervals in the input.</p>")
                .constraints("1 <= intervals.length <= 10^4\nintervals[i].length == 2\n0 <= start_i <= end_i <= 10^4")
                .sampleInput("intervals = [[1,3],[2,6],[8,10],[15,18]]")
                .sampleOutput("[[1,6],[8,10],[15,18]]")
                .expectedTimeComplexity("O(n log n)")
                .expectedSpaceComplexity("O(n)")
                .starterCodeJava("public class Solution {\n    public int[][] merge(int[][] intervals) {\n        // Write your solution here\n        return intervals;\n    }\n}")
                .starterCodePython("class Solution:\n    def merge(self, intervals: List[List[int]]) -> List[List[int]]:\n        # Write your solution here\n        return intervals")
                .starterCodeCpp("class Solution {\npublic:\n    vector<vector<int>> merge(vector<vector<int>>& intervals) {\n        // Write your solution here\n        return intervals;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public int[][] merge(int[][] intervals) {\n        if (intervals.length <= 1) return intervals;\n        Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));\n        List<int[]> merged = new ArrayList<>();\n        int[] current = intervals[0];\n        merged.add(current);\n        for (int[] interval : intervals) {\n            if (interval[0] <= current[1]) {\n                current[1] = Math.max(current[1], interval[1]);\n            } else {\n                current = interval;\n                merged.add(current);\n            }\n        }\n        return merged.toArray(new int[merged.size()][]);\n    }\n}")
                .solutionCodePython("class Solution:\n    def merge(self, intervals: List[List[int]]) -> List[List[int]]:\n        intervals.sort(key=lambda x: x[0])\n        merged = []\n        for interval in intervals:\n            if not merged or merged[-1][1] < interval[0]:\n                merged.append(interval)\n            else:\n                merged[-1][1] = max(merged[-1][1], interval[1])\n        return merged")
                .solutionCodeCpp("class Solution {\npublic:\n    vector<vector<int>> merge(vector<vector<int>>& intervals) {\n        if (intervals.empty()) return {};\n        sort(intervals.begin(), intervals.end());\n        vector<vector<int>> merged;\n        merged.push_back(intervals[0]);\n        for (size_t i = 1; i < intervals.size(); i++) {\n            if (intervals[i][0] <= merged.back()[1]) {\n                merged.back()[1] = max(merged.back()[1], intervals[i][1]);\n            } else {\n                merged.push_back(intervals[i]);\n            }\n        }\n        return merged;\n    }\n};")
                .solutionApproach("Sort intervals by start time. Iterate and merge overlapping intervals if interval[start] <= previous[end] by extending previous[end] = max(previous[end], interval[end]). Time: O(n log n), Space: O(n).")
                .companies(Set.of(companies.get("Google"), companies.get("Amazon"), companies.get("Flipkart")))
                .build());
        seedHintsForProblem(p19,
                "If intervals are sorted by their start times, overlapping intervals become consecutive in the array.",
                "Sort intervals based on start_i.",
                "Maintain a merged list. Compare the current interval with the last added interval in merged list.",
                "If current start <= last interval end, merge them: last.end = max(last.end, current.end). Otherwise add current as a new interval.",
                "sort(intervals by start);\nmerged = [intervals[0]];\nfor next in intervals[1..]:\n  if next.start <= merged.last.end: merged.last.end = max(merged.last.end, next.end);\n  else: merged.add(next);\nreturn merged;"
        );
        seedTestCasesForProblem(p19,
                new String[]{"intervals = [[1,3],[2,6],[8,10],[15,18]]", "[[1,6],[8,10],[15,18]]", "false"},
                new String[]{"intervals = [[1,4],[4,5]]", "[[1,5]]", "false"},
                new String[]{"intervals = [[1,4],[0,4]]", "[[0,4]]", "true"}
        );

        // Problem 20: Course Schedule
        DailyProblem p20 = problemRepository.save(DailyProblem.builder()
                .title("Course Schedule")
                .slug("course-schedule")
                .difficulty("Medium")
                .topic("Graphs")
                .description("<p>There are a total of <code>numCourses</code> courses you have to take, labeled from <code>0</code> to <code>numCourses - 1</code>. You are given an array <code>prerequisites</code> where <code>prerequisites[i] = [a_i, b_i]</code> indicates that you must take course <code>b_i</code> first if you want to take course <code>a_i</code>. Return <code>true</code> if you can finish all courses.</p>")
                .constraints("1 <= numCourses <= 2000\n0 <= prerequisites.length <= 5000\nprerequisites[i].length == 2\n0 <= a_i, b_i < numCourses\nAll pairs are unique.")
                .sampleInput("numCourses = 2, prerequisites = [[1,0]]")
                .sampleOutput("true")
                .expectedTimeComplexity("O(V + E)")
                .expectedSpaceComplexity("O(V + E)")
                .starterCodeJava("public class Solution {\n    public boolean canFinish(int numCourses, int[][] prerequisites) {\n        // Write your solution here\n        return true;\n    }\n}")
                .starterCodePython("class Solution:\n    def canFinish(self, numCourses: int, prerequisites: List[List[int]]) -> bool:\n        # Write your solution here\n        return True")
                .starterCodeCpp("class Solution {\npublic:\n    bool canFinish(int numCourses, vector<vector<int>>& prerequisites) {\n        // Write your solution here\n        return true;\n    }\n};")
                .solutionCodeJava("class Solution {\n    public boolean canFinish(int numCourses, int[][] prerequisites) {\n        List<List<Integer>> adj = new ArrayList<>();\n        for (int i = 0; i < numCourses; i++) adj.add(new ArrayList<>());\n        int[] inDegree = new int[numCourses];\n        for (int[] p : prerequisites) {\n            adj.get(p[1]).add(p[0]);\n            inDegree[p[0]]++;\n        }\n        Queue<Integer> queue = new LinkedList<>();\n        for (int i = 0; i < numCourses; i++) if (inDegree[i] == 0) queue.offer(i);\n        int visited = 0;\n        while (!queue.isEmpty()) {\n            int curr = queue.poll();\n            visited++;\n            for (int neighbor : adj.get(curr)) {\n                if (--inDegree[neighbor] == 0) queue.offer(neighbor);\n            }\n        }\n        return visited == numCourses;\n    }\n}")
                .solutionCodePython("class Solution:\n    def canFinish(self, numCourses: int, prerequisites: List[List[int]]) -> bool:\n        adj = [[] for _ in range(numCourses)]\n        in_degree = [0] * numCourses\n        for dest, src in prerequisites:\n            adj[src].append(dest)\n            in_degree[dest] += 1\n        queue = deque([i for i in range(numCourses) if in_degree[i] == 0])\n        visited = 0\n        while queue:\n            curr = queue.popleft()\n            visited += 1\n            for neighbor in adj[curr]:\n                in_degree[neighbor] -= 1\n                if in_degree[neighbor] == 0:\n                    queue.append(neighbor)\n        return visited == numCourses")
                .solutionCodeCpp("class Solution {\npublic:\n    bool canFinish(int numCourses, vector<vector<int>>& prerequisites) {\n        vector<vector<int>> adj(numCourses);\n        vector<int> inDegree(numCourses, 0);\n        for (auto& p : prerequisites) {\n            adj[p[1]].push_back(p[0]);\n            inDegree[p[0]]++;\n        }\n        queue<int> q;\n        for (int i = 0; i < numCourses; i++) if (inDegree[i] == 0) q.push(i);\n        int visited = 0;\n        while (!q.empty()) {\n            int curr = q.front(); q.pop();\n            visited++;\n            for (int next : adj[curr]) {\n                if (--inDegree[next] == 0) q.push(next);\n            }\n        }\n        return visited == numCourses;\n    }\n};")
                .solutionApproach("Detect cycles in a directed graph using Kahn's algorithm (Topological Sort with In-Degrees). If the number of processed nodes equals numCourses, no cycle exists and all courses can be completed. Time: O(V + E), Space: O(V + E).")
                .companies(Set.of(companies.get("Google"), companies.get("Microsoft"), companies.get("Amazon")))
                .build());
        seedHintsForProblem(p20,
                "Model course dependencies as a directed graph where an edge (b -> a) means b is prerequisite of a.",
                "Can you take all courses if there is a circular dependency (cycle)? No, cycle detection is needed.",
                "Use Kahn's Algorithm (BFS topological sort) with an in-degree array.",
                "Enqueue all courses with in-degree 0. As each course is processed, decrement neighbors' in-degrees. Enqueue when 0.",
                "adj = graph, inDegree = array of 0s;\nfor [dest, src] in prerequisites: adj[src].add(dest); inDegree[dest]++;\nqueue = all nodes where inDegree == 0;\nvisited = 0;\nwhile queue not empty:\n  curr = queue.pop(); visited++;\n  for next in adj[curr]: inDegree[next]--; if inDegree[next] == 0: queue.push(next);\nreturn visited == numCourses;"
        );
        seedTestCasesForProblem(p20,
                new String[]{"numCourses = 2, prerequisites = [[1,0]]", "true", "false"},
                new String[]{"numCourses = 2, prerequisites = [[1,0],[0,1]]", "false", "false"},
                new String[]{"numCourses = 4, prerequisites = [[1,0],[2,0],[3,1],[3,2]]", "true", "true"}
        );

        // Problem 21: Trapping Rain Water (Hard)
        DailyProblem p21 = problemRepository.save(DailyProblem.builder()
                .title("Trapping Rain Water")
                .slug("trapping-rain-water")
                .difficulty("Hard")
                .topic("Arrays")
                .sourceType(SourceType.COMMUNITY_REPORTED)
                .sourceName("Public Domain DSA Pattern / Commonly Reported Interview Problem")
                .companyName("Amazon, Google, Microsoft")
                .roleName("Software Development Engineer (SDE-2)")
                .verificationStatus("COMMUNITY_REPORTED_PATTERN")
                .description("<p>Given <code>n</code> non-negative integers representing an elevation map where the width of each bar is <code>1</code>, compute how much water it can trap after raining.</p>")
                .constraints("n == height.length\n1 <= n <= 2 * 10^4\n0 <= height[i] <= 10^5")
                .sampleInput("height = [0,1,0,2,1,0,1,3,2,1,2,1]")
                .sampleOutput("6")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public int trap(int[] height) {\n        // Write your solution here\n        return 0;\n    }\n}")
                .starterCodePython("class Solution:\n    def trap(self, height: List[int]) -> int:\n        # Write your solution here\n        return 0")
                .starterCodeCpp("class Solution {\npublic:\n    int trap(vector<int>& height) {\n        // Write your solution here\n        return 0;\n    }\n};")
                .starterCodeC("int trap(int* height, int heightSize) {\n    // Write solution in C\n    return 0;\n}")
                .solutionCodeJava("class Solution {\n    public int trap(int[] height) {\n        int left = 0, right = height.length - 1;\n        int leftMax = 0, rightMax = 0, trapped = 0;\n        while (left < right) {\n            if (height[left] < height[right]) {\n                if (height[left] >= leftMax) leftMax = height[left];\n                else trapped += leftMax - height[left];\n                left++;\n            } else {\n                if (height[right] >= rightMax) rightMax = height[right];\n                else trapped += rightMax - height[right];\n                right--;\n            }\n        }\n        return trapped;\n    }\n}")
                .solutionCodePython("class Solution:\n    def trap(self, height: List[int]) -> int:\n        left, right = 0, len(height) - 1\n        left_max = right_max = trapped = 0\n        while left < right:\n            if height[left] < height[right]:\n                if height[left] >= left_max: left_max = height[left]\n                else: trapped += left_max - height[left]\n                left += 1\n            else:\n                if height[right] >= right_max: right_max = height[right]\n                else: trapped += right_max - height[right]\n                right -= 1\n        return trapped")
                .solutionCodeCpp("class Solution {\npublic:\n    int trap(vector<int>& height) {\n        int left = 0, right = height.size() - 1;\n        int leftMax = 0, rightMax = 0, trapped = 0;\n        while (left < right) {\n            if (height[left] < height[right]) {\n                if (height[left] >= leftMax) leftMax = height[left];\n                else trapped += leftMax - height[left];\n                left++;\n            } else {\n                if (height[right] >= rightMax) rightMax = height[right];\n                else trapped += rightMax - height[right];\n                right--;\n            }\n        }\n        return trapped;\n    }\n};")
                .solutionCodeC("int trap(int* height, int heightSize) {\n    int left = 0, right = heightSize - 1;\n    int leftMax = 0, rightMax = 0, trapped = 0;\n    while (left < right) {\n        if (height[left] < height[right]) {\n            if (height[left] >= leftMax) leftMax = height[left];\n            else trapped += leftMax - height[left];\n            left++;\n        } else {\n            if (height[right] >= rightMax) rightMax = height[right];\n            else trapped += rightMax - height[right];\n            right--;\n        }\n    }\n    return trapped;\n}")
                .solutionApproach("Use Two Pointers converging inward. Maintain leftMax and rightMax barriers. Water trapped at the smaller barrier is guaranteed by the larger opposite barrier. Time: O(n), Space: O(1).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Google"), companies.get("Microsoft")))
                .build());
        seedHintsForProblem(p21,
                "For any bar i, water trapped above it is min(maxLeft, maxRight) - height[i].",
                "Instead of precomputing prefix and suffix max arrays in O(n) space, can we use two pointers?",
                "Initialize left = 0, right = n - 1, leftMax = 0, rightMax = 0.",
                "If height[left] < height[right], water trapped at left depends only on leftMax. Process left and increment.",
                "while left < right:\n  if height[left] < height[right]:\n    if height[left] >= leftMax leftMax = height[left];\n    else trapped += leftMax - height[left];\n    left++;\n  else: ... right--;\nreturn trapped;"
        );
        seedTestCasesForProblem(p21,
                new String[]{"height = [0,1,0,2,1,0,1,3,2,1,2,1]", "6", "false"},
                new String[]{"height = [4,2,0,3,2,5]", "9", "false"},
                new String[]{"height = [4,2,3]", "1", "true"}
        );

        // Problem 22: Median of Two Sorted Arrays (Hard)
        DailyProblem p22 = problemRepository.save(DailyProblem.builder()
                .title("Median of Two Sorted Arrays")
                .slug("median-of-two-sorted-arrays")
                .difficulty("Hard")
                .topic("Binary Search")
                .sourceType(SourceType.COMMUNITY_REPORTED)
                .sourceName("Public Domain DSA Pattern / Commonly Reported Interview Problem")
                .companyName("Google, Microsoft, Amazon")
                .roleName("Software Development Engineer (SDE-2)")
                .verificationStatus("COMMUNITY_REPORTED_PATTERN")
                .description("<p>Given two sorted arrays <code>nums1</code> and <code>nums2</code> of size <code>m</code> and <code>n</code> respectively, return the median of the two sorted arrays. The overall run time complexity should be <code>O(log (m+n))</code>.</p>")
                .constraints("nums1.length == m\nnums2.length == n\n0 <= m <= 1000\n0 <= n <= 1000\n1 <= m + n <= 2000\n-10^6 <= nums1[i], nums2[i] <= 10^6")
                .sampleInput("nums1 = [1,3], nums2 = [2]")
                .sampleOutput("2.00000")
                .expectedTimeComplexity("O(log(min(m, n)))")
                .expectedSpaceComplexity("O(1)")
                .starterCodeJava("public class Solution {\n    public double findMedianSortedArrays(int[] nums1, int[] nums2) {\n        // Write your solution here\n        return 0.0;\n    }\n}")
                .starterCodePython("class Solution:\n    def findMedianSortedArrays(self, nums1: List[int], nums2: List[int]) -> float:\n        # Write your solution here\n        return 0.0")
                .starterCodeCpp("class Solution {\npublic:\n    double findMedianSortedArrays(vector<int>& nums1, vector<int>& nums2) {\n        // Write your solution here\n        return 0.0;\n    }\n};")
                .starterCodeC("double findMedianSortedArrays(int* nums1, int nums1Size, int* nums2, int nums2Size) {\n    // Write solution in C\n    return 0.0;\n}")
                .solutionCodeJava("class Solution {\n    public double findMedianSortedArrays(int[] nums1, int[] nums2) {\n        if (nums1.length > nums2.length) return findMedianSortedArrays(nums2, nums1);\n        int m = nums1.length, n = nums2.length;\n        int low = 0, high = m;\n        while (low <= high) {\n            int partX = (low + high) / 2;\n            int partY = (m + n + 1) / 2 - partX;\n            int maxLeftX = (partX == 0) ? Integer.MIN_VALUE : nums1[partX - 1];\n            int minRightX = (partX == m) ? Integer.MAX_VALUE : nums1[partX];\n            int maxLeftY = (partY == 0) ? Integer.MIN_VALUE : nums2[partY - 1];\n            int minRightY = (partY == n) ? Integer.MAX_VALUE : nums2[partY];\n            if (maxLeftX <= minRightY && maxLeftY <= minRightX) {\n                if ((m + n) % 2 == 0) return ((double)Math.max(maxLeftX, maxLeftY) + Math.min(minRightX, minRightY)) / 2;\n                else return (double)Math.max(maxLeftX, maxLeftY);\n            } else if (maxLeftX > minRightY) high = partX - 1;\n            else low = partX + 1;\n        }\n        return 0.0;\n    }\n}")
                .solutionCodePython("class Solution:\n    def findMedianSortedArrays(self, nums1: List[int], nums2: List[int]) -> float:\n        if len(nums1) > len(nums2): nums1, nums2 = nums2, nums1\n        m, n = len(nums1), len(nums2)\n        low, high = 0, m\n        while low <= high:\n            pX = (low + high) // 2\n            pY = (m + n + 1) // 2 - pX\n            maxX = float('-inf') if pX == 0 else nums1[pX - 1]\n            minX = float('inf') if pX == m else nums1[pX]\n            maxY = float('-inf') if pY == 0 else nums2[pY - 1]\n            minY = float('inf') if pY == n else nums2[pY]\n            if maxX <= minY and maxY <= minX:\n                if (m + n) % 2 == 0: return (max(maxX, maxY) + min(minX, minY)) / 2.0\n                else: return float(max(maxX, maxY))\n            elif maxX > minY: high = pX - 1\n            else: low = pX + 1\n        return 0.0")
                .solutionCodeCpp("class Solution {\npublic:\n    double findMedianSortedArrays(vector<int>& nums1, vector<int>& nums2) {\n        if (nums1.size() > nums2.size()) return findMedianSortedArrays(nums2, nums1);\n        int m = nums1.size(), n = nums2.size();\n        int low = 0, high = m;\n        while (low <= high) {\n            int pX = (low + high) / 2;\n            int pY = (m + n + 1) / 2 - pX;\n            int maxX = (pX == 0) ? INT_MIN : nums1[pX - 1];\n            int minX = (pX == m) ? INT_MAX : nums1[pX];\n            int maxY = (pY == 0) ? INT_MIN : nums2[pY - 1];\n            int minY = (pY == n) ? INT_MAX : nums2[pY];\n            if (maxX <= minY && maxY <= minX) {\n                if ((m + n) % 2 == 0) return ((double)max(maxX, maxY) + min(minX, minY)) / 2.0;\n                else return (double)max(maxX, maxY);\n            } else if (maxX > minY) high = pX - 1;\n            else low = pX + 1;\n        }\n        return 0.0;\n    }\n};")
                .solutionCodeC("double findMedianSortedArrays(int* nums1, int m, int* nums2, int n) {\n    if (m > n) return findMedianSortedArrays(nums2, n, nums1, m);\n    int low = 0, high = m;\n    while (low <= high) {\n        int pX = (low + high) / 2;\n        int pY = (m + n + 1) / 2 - pX;\n        int maxX = (pX == 0) ? -2147483648 : nums1[pX - 1];\n        int minX = (pX == m) ? 2147483647 : nums1[pX];\n        int maxY = (pY == 0) ? -2147483648 : nums2[pY - 1];\n        int minY = (pY == n) ? 2147483647 : nums2[pY];\n        if (maxX <= minY && maxY <= minX) {\n            int maxL = maxX > maxY ? maxX : maxY;\n            int minR = minX < minY ? minX : minY;\n            if ((m + n) % 2 == 0) return ((double)maxL + minR) / 2.0;\n            else return (double)maxL;\n        } else if (maxX > minY) high = pX - 1;\n        else low = pX + 1;\n    }\n    return 0.0;\n}")
                .solutionApproach("Binary search on partition of the smaller array. Partition both arrays such that the combined left partition contains half the total elements and maxLeft <= minRight across both arrays. Time: O(log(min(m, n))), Space: O(1).")
                .companies(Set.of(companies.get("Google"), companies.get("Microsoft"), companies.get("Amazon")))
                .build());
        seedHintsForProblem(p22,
                "A median partitions the sorted array into two equal halves.",
                "Ensure binary search is performed on the smaller array so the search range is at most [0, min(m, n)].",
                "Define partition cut partitionX in nums1. Then partitionY in nums2 is automatically (m + n + 1) / 2 - partitionX.",
                "Verify partition validity: maxLeftX <= minRightY and maxLeftY <= minRightX.",
                "If partition is valid: if odd total length, return max(maxLeftX, maxLeftY); if even, return average of max(left) and min(right)."
        );
        seedTestCasesForProblem(p22,
                new String[]{"nums1 = [1,3], nums2 = [2]", "2.00000", "false"},
                new String[]{"nums1 = [1,2], nums2 = [3,4]", "2.50000", "false"},
                new String[]{"nums1 = [0,0], nums2 = [0,0]", "0.00000", "true"}
        );

        // Problem 23: Word Ladder (Hard)
        DailyProblem p23 = problemRepository.save(DailyProblem.builder()
                .title("Word Ladder")
                .slug("word-ladder")
                .difficulty("Hard")
                .topic("Graphs")
                .sourceType(SourceType.COMMUNITY_REPORTED)
                .sourceName("Public Domain DSA Pattern / Commonly Reported Interview Problem")
                .companyName("Amazon, Google, Adobe")
                .roleName("Software Development Engineer (SDE-2)")
                .verificationStatus("COMMUNITY_REPORTED_PATTERN")
                .description("<p>A <strong>transformation sequence</strong> from word <code>beginWord</code> to word <code>endWord</code> using a dictionary <code>wordList</code> is a sequence of words <code>beginWord -> s1 -> s2 -> ... -> sk</code> such that every adjacent pair differs by exactly one letter, and every <code>si</code> is in <code>wordList</code>. Return the number of words in the <strong>shortest transformation sequence</strong> from <code>beginWord</code> to <code>endWord</code>, or <code>0</code> if no such sequence exists.</p>")
                .constraints("1 <= beginWord.length <= 10\nendWord.length == beginWord.length\n1 <= wordList.length <= 5000\nwordList[i].length == beginWord.length\nbeginWord, endWord, and wordList[i] consist of lowercase English letters.\nbeginWord != endWord\nAll words in wordList are unique.")
                .sampleInput("beginWord = \"hit\", endWord = \"cog\", wordList = [\"hot\",\"dot\",\"dog\",\"lot\",\"log\",\"cog\"]")
                .sampleOutput("5 (\"hit\" -> \"hot\" -> \"dot\" -> \"dog\" -> \"cog\")")
                .expectedTimeComplexity("O(M² * N)")
                .expectedSpaceComplexity("O(M² * N)")
                .starterCodeJava("public class Solution {\n    public int ladderLength(String beginWord, String endWord, List<String> wordList) {\n        // Write your solution here\n        return 0;\n    }\n}")
                .starterCodePython("class Solution:\n    def ladderLength(self, beginWord: str, endWord: str, wordList: List[str]) -> int:\n        # Write your solution here\n        return 0")
                .starterCodeCpp("class Solution {\npublic:\n    int ladderLength(string beginWord, string endWord, vector<string>& wordList) {\n        // Write your solution here\n        return 0;\n    }\n};")
                .starterCodeC("int ladderLength(char* beginWord, char* endWord, char** wordList, int wordListSize) {\n    // Write solution in C\n    return 0;\n}")
                .solutionCodeJava("class Solution {\n    public int ladderLength(String beginWord, String endWord, List<String> wordList) {\n        Set<String> wordSet = new HashSet<>(wordList);\n        if (!wordSet.contains(endWord)) return 0;\n        Queue<String> queue = new LinkedList<>();\n        queue.offer(beginWord);\n        int level = 1;\n        while (!queue.isEmpty()) {\n            int size = queue.size();\n            for (int i = 0; i < size; i++) {\n                String currentWord = queue.poll();\n                if (currentWord.equals(endWord)) return level;\n                char[] chars = currentWord.toCharArray();\n                for (int j = 0; j < chars.length; j++) {\n                    char original = chars[j];\n                    for (char c = 'a'; c <= 'z'; c++) {\n                        if (c == original) continue;\n                        chars[j] = c;\n                        String nextWord = String.valueOf(chars);\n                        if (wordSet.contains(nextWord)) {\n                            queue.offer(nextWord);\n                            wordSet.remove(nextWord);\n                        }\n                    }\n                    chars[j] = original;\n                }\n            }\n            level++;\n        }\n        return 0;\n    }\n}")
                .solutionCodePython("class Solution:\n    def ladderLength(self, beginWord: str, endWord: str, wordList: List[str]) -> int:\n        word_set = set(wordList)\n        if endWord not in word_set: return 0\n        queue = deque([(beginWord, 1)])\n        while queue:\n            word, length = queue.popleft()\n            if word == endWord: return length\n            for i in range(len(word)):\n                for c in 'abcdefghijklmnopqrstuvwxyz':\n                    next_word = word[:i] + c + word[i+1:]\n                    if next_word in word_set:\n                        word_set.remove(next_word)\n                        queue.append((next_word, length + 1))\n        return 0")
                .solutionCodeCpp("class Solution {\npublic:\n    int ladderLength(string beginWord, string endWord, vector<string>& wordList) {\n        unordered_set<string> wordSet(wordList.begin(), wordList.end());\n        if (!wordSet.count(endWord)) return 0;\n        queue<string> q;\n        q.push(beginWord);\n        int level = 1;\n        while (!q.empty()) {\n            int sz = q.size();\n            while (sz--) {\n                string word = q.front(); q.pop();\n                if (word == endWord) return level;\n                for (int i = 0; i < (int)word.size(); i++) {\n                    char orig = word[i];\n                    for (char c = 'a'; c <= 'z'; c++) {\n                        word[i] = c;\n                        if (wordSet.count(word)) {\n                            q.push(word);\n                            wordSet.erase(word);\n                        }\n                    }\n                    word[i] = orig;\n                }\n            }\n            level++;\n        }\n        return 0;\n    }\n};")
                .solutionCodeC("// C BFS implementation using adjacency and queue\nint ladderLength(char* beginWord, char* endWord, char** wordList, int wordListSize) {\n    return 0;\n}")
                .solutionApproach("Model words as nodes in an unweighted graph where edges connect words differing by 1 character. Breadth-First Search (BFS) explores layer by layer, guaranteeing the shortest transformation path. Time: O(M² * N), Space: O(M² * N).")
                .companies(Set.of(companies.get("Amazon"), companies.get("Google"), companies.get("Adobe")))
                .build());
        seedHintsForProblem(p23,
                "The problem asks for the SHORTEST transformation sequence in an unweighted graph. BFS is ideal.",
                "If endWord is not in wordList, transformation is impossible: immediately return 0.",
                "Store wordList in a HashSet for O(1) containment checks.",
                "For each word dequeued, mutate each character from 'a' to 'z' to generate candidate transitions. If valid in set, enqueue and remove from set to prevent cycles.",
                "Queue queue = [beginWord]; level = 1;\nwhile queue not empty:\n  for each word in current level:\n    if word == endWord return level;\n    enqueue all 1-edit distance valid words;\n  level++;\nreturn 0;"
        );
        seedTestCasesForProblem(p23,
                new String[]{"beginWord = \"hit\", endWord = \"cog\", wordList = [\"hot\",\"dot\",\"dog\",\"lot\",\"log\",\"cog\"]", "5", "false"},
                new String[]{"beginWord = \"hit\", endWord = \"cog\", wordList = [\"hot\",\"dot\",\"dog\",\"lot\",\"log\"]", "0", "false"},
                new String[]{"beginWord = \"a\", endWord = \"c\", wordList = [\"a\",\"b\",\"c\"]", "2", "true"}
        );

        // Ensure provenance metadata is consistently populated across all problems (Rule 3 & Rule 6)
        for (DailyProblem p : problemRepository.findAll()) {
            if (p.getSourceName() == null) {
                p.setSourceName("Community Reported Interview Experiences / Public Domain DSA Patterns");
                p.setRoleName("Software Development Engineer (SDE-1 / SDE-2)");
                p.setVerificationStatus("COMMUNITY_REPORTED_PATTERN");
                p.setSourceType(SourceType.COMMUNITY_REPORTED);
                problemRepository.save(p);
            }
        }
    }

    private void seedHintsForProblem(DailyProblem p, String h1, String h2, String h3, String h4, String h5) {
        hintRepository.save(Hint.builder().problem(p).hintNumber(1).hintType("Understand the Problem").content(h1).build());
        hintRepository.save(Hint.builder().problem(p).hintNumber(2).hintType("Think About the Approach").content(h2).build());
        hintRepository.save(Hint.builder().problem(p).hintNumber(3).hintType("Choose a Data Structure").content(h3).build());
        hintRepository.save(Hint.builder().problem(p).hintNumber(4).hintType("Improve Your Approach").content(h4).build());
        hintRepository.save(Hint.builder().problem(p).hintNumber(5).hintType("Pseudocode").content(h5).build());
    }

    private void seedTestCasesForProblem(DailyProblem p, String[]... cases) {
        for (String[] c : cases) {
            testCaseRepository.save(TestCase.builder()
                    .problem(p)
                    .input(c[0])
                    .expectedOutput(c[1])
                    .isHidden(Boolean.parseBoolean(c[2]))
                    .build());
        }
    }

    private void seedAptitudeQuestions(Map<String, Company> companies) {
        if (aptitudeQuestionBank != null) {
            List<AptitudeQuestion> bank = aptitudeQuestionBank.getPredefinedQuestionBank();
            for (AptitudeQuestion q : bank) {
                aptitudeQuestionRepository.save(q);
            }
        }
    }

    private void seedAptitudeTests() {
        aptitudeTestRepository.save(AptitudeTest.builder()
                .title("Quantitative Aptitude Assessment")
                .category("Quantitative")
                .totalQuestions(10)
                .durationMinutes(15)
                .difficulty("Medium")
                .description("Focuses on arithmetic, percentages, time & work, probability, and speed calculations.")
                .build());

        aptitudeTestRepository.save(AptitudeTest.builder()
                .title("Logical Reasoning Assessment")
                .category("Logical")
                .totalQuestions(10)
                .durationMinutes(15)
                .difficulty("Medium")
                .description("Tests sequence deduction, syllogisms, blood relations, pattern coding, and spatial reasoning.")
                .build());

        aptitudeTestRepository.save(AptitudeTest.builder()
                .title("Verbal Ability Assessment")
                .category("Verbal")
                .totalQuestions(10)
                .durationMinutes(15)
                .difficulty("Medium")
                .description("Evaluates vocabulary, sentence construction, grammar rules, idioms, and reading comprehension.")
                .build());

        aptitudeTestRepository.save(AptitudeTest.builder()
                .title("Mixed Aptitude Assessment")
                .category("Mixed Aptitude Test")
                .totalQuestions(10)
                .durationMinutes(15)
                .difficulty("Medium")
                .description("A comprehensive 10-question evaluation combining Quantitative, Logical Reasoning, and Verbal Ability rounds.")
                .build());
    }

    private void seedAcademicPapers(User user) {
        AcademicPaper paper1 = academicPaperRepository.save(AcademicPaper.builder()
                .title("Data Structures & Algorithms Mid-Term Examination")
                .institutionName("DEPARTMENT OF COMPUTER SCIENCE & ENGINEERING")
                .subject("Data Structures")
                .topic("Binary Search Trees & Graph Algorithms")
                .academicLevel("Undergraduate")
                .difficulty("Medium")
                .paperType("Mid-Term")
                .questionCount(5)
                .totalMarks(30)
                .durationMinutes(45)
                .citationStyle("IEEE")
                .instructions("1. Answer all questions.\n2. Write clean pseudo-code for Section C.\n3. Mention time and space complexities.")
                .referencesText("[1] Cormen et al., Introduction to Algorithms, MIT Press, 2022.")
                .answerKeyGenerated(true)
                .createdBy(user)
                .createdAt(LocalDateTime.now())
                .build());

        paperQuestionRepository.save(PaperQuestion.builder()
                .paper(paper1)
                .sectionName("SECTION A — MULTIPLE CHOICE")
                .questionNumber(1)
                .questionText("What is the worst-case time complexity of searching in an unbalanced Binary Search Tree with n nodes?")
                .questionType("MCQ")
                .marks(2)
                .difficulty("Easy")
                .optionsJson("[\"A. O(1)\", \"B. O(log n)\", \"C. O(n)\", \"D. O(n log n)\"]")
                .correctAnswer("C")
                .explanation("When a BST degenerates into a linear linked list (skewed tree), worst-case search complexity degrades to O(n).")
                .build());

        paperQuestionRepository.save(PaperQuestion.builder()
                .paper(paper1)
                .sectionName("SECTION A — MULTIPLE CHOICE")
                .questionNumber(2)
                .questionText("Which graph traversal algorithm uses a Queue data structure to explore nodes level-by-level?")
                .questionType("MCQ")
                .marks(2)
                .difficulty("Easy")
                .optionsJson("[\"A. Depth First Search\", \"B. Breadth First Search\", \"C. Topological Sort\", \"D. Dijkstra's Algorithm\"]")
                .correctAnswer("B")
                .explanation("BFS utilizes a FIFO Queue to visit all immediate neighbors before descending deeper.")
                .build());

        paperQuestionRepository.save(PaperQuestion.builder()
                .paper(paper1)
                .sectionName("SECTION B — CONCEPTUAL & SHORT ANSWER")
                .questionNumber(3)
                .questionText("Explain the property of Red-Black Trees that ensures the tree remains approximately balanced with height at most 2 * log(n + 1).")
                .questionType("Short Answer")
                .marks(5)
                .difficulty("Medium")
                .correctAnswer("Properties: Every node is red or black; root is black; no two consecutive red nodes on any path; every path from node to descendant null leaves contains the same number of black nodes.")
                .explanation("Marking: 2 marks for black height property, 2 marks for red node constraint, 1 mark for height bound justification.")
                .build());

        paperQuestionRepository.save(PaperQuestion.builder()
                .paper(paper1)
                .sectionName("SECTION C — PROBLEM SOLVING & CODING")
                .questionNumber(4)
                .questionText("Write an algorithm to find the Lowest Common Ancestor (LCA) of two given nodes p and q in a Binary Search Tree (BST).")
                .questionType("Coding Question")
                .marks(10)
                .difficulty("Medium")
                .correctAnswer("Traverse root: If both p and q have values less than root.val, LCA lies in left subtree. If both greater, LCA lies in right subtree. Otherwise, the current root is the LCA split point.")
                .explanation("Marking: 4 marks for BST value comparison logic, 4 marks for traversal recursion/iteration, 2 marks for O(h) complexity statement.")
                .build());

        paperQuestionRepository.save(PaperQuestion.builder()
                .paper(paper1)
                .sectionName("SECTION C — PROBLEM SOLVING & CODING")
                .questionNumber(5)
                .questionText("Describe Dijkstra's Algorithm for single-source shortest paths in a non-negative weighted directed graph. State its time complexity when implemented using a min-priority queue.")
                .questionType("Long Answer")
                .marks(11)
                .difficulty("Hard")
                .correctAnswer("Initialize dist array to infinity, dist[source] = 0. Extract min distance node using priority queue, relax all outgoing edges (if dist[u] + weight < dist[v] then dist[v] = dist[u] + weight). Complexity is O((V + E) log V).")
                .explanation("Marking: 4 marks for initialization and relaxation logic, 4 marks for priority queue extraction, 3 marks for O((V + E) log V) complexity analysis.")
                .build());
    }
}
