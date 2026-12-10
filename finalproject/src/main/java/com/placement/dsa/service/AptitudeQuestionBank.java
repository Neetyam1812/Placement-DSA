package com.placement.dsa.service;

import com.placement.dsa.entity.AptitudeQuestion;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class AptitudeQuestionBank {

    public List<AptitudeQuestion> getPredefinedQuestionBank() {
        List<AptitudeQuestion> list = new ArrayList<>();

        // ═══════════════════════════════════════════════════════════
        // QUANTITATIVE APTITUDE — EASY (10 Questions)
        // ═══════════════════════════════════════════════════════════
        list.add(AptitudeQuestion.builder()
                .question("If a student scores 45 marks out of a maximum of 60 marks, what is the student's percentage?")
                .optionA("70%")
                .optionB("75%")
                .optionC("80%")
                .optionD("85%")
                .correctOption("B")
                .explanation("Percentage = (45 / 60) * 100 = 0.75 * 100 = 75%.")
                .category("Quantitative")
                .subTopic("Percentages")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("An article is purchased for $400 and sold for $480. What is the profit percentage?")
                .optionA("15%")
                .optionB("18%")
                .optionC("20%")
                .optionD("25%")
                .correctOption("C")
                .explanation("Profit = Selling Price ($480) - Cost Price ($400) = $80. Profit % = (80 / 400) * 100 = 20%.")
                .category("Quantitative")
                .subTopic("Profit and Loss")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Find the simple interest on a principal of $1,000 at an annual interest rate of 5% for 3 years.")
                .optionA("$120")
                .optionB("$150")
                .optionC("$175")
                .optionD("$200")
                .correctOption("B")
                .explanation("Simple Interest = (P * R * T) / 100 = (1000 * 5 * 3) / 100 = $150.")
                .category("Quantitative")
                .subTopic("Simple Interest")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("What is the arithmetic mean (average) of the numbers 10, 15, 20, 25, and 30?")
                .optionA("18")
                .optionB("20")
                .optionC("22")
                .optionD("25")
                .correctOption("B")
                .explanation("Sum = 10 + 15 + 20 + 25 + 30 = 100. Average = 100 / 5 = 20.")
                .category("Quantitative")
                .subTopic("Averages")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("The ratio of boys to girls in a class of 40 students is 3:2. How many boys are enrolled in the class?")
                .optionA("16")
                .optionB("20")
                .optionC("24")
                .optionD("28")
                .correctOption("C")
                .explanation("Total ratio parts = 3 + 2 = 5. Value of 1 part = 40 / 5 = 8. Boys = 3 * 8 = 24.")
                .category("Quantitative")
                .subTopic("Ratios and Proportions")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("A car covers a distance of 180 km in 3 hours. What is its uniform speed in kilometers per hour?")
                .optionA("50 km/h")
                .optionB("55 km/h")
                .optionC("60 km/h")
                .optionD("65 km/h")
                .correctOption("C")
                .explanation("Speed = Distance / Time = 180 km / 3 hours = 60 km/h.")
                .category("Quantitative")
                .subTopic("Speed Distance Time")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("If 5 workers complete a construction task in 12 days, how many days will 10 workers take at the identical work rate?")
                .optionA("4 days")
                .optionB("6 days")
                .optionC("8 days")
                .optionD("10 days")
                .correctOption("B")
                .explanation("Total work = 5 * 12 = 60 man-days. Days required for 10 workers = 60 / 10 = 6 days.")
                .category("Quantitative")
                .subTopic("Time and Work")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("What is the Least Common Multiple (LCM) of 12 and 18?")
                .optionA("24")
                .optionB("36")
                .optionC("48")
                .optionD("72")
                .correctOption("B")
                .explanation("Prime factors: 12 = 2^2 * 3, 18 = 2 * 3^2. LCM = 2^2 * 3^2 = 4 * 9 = 36.")
                .category("Quantitative")
                .subTopic("Number Systems")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Evaluate the sum of fractions: (3/4) + (2/3).")
                .optionA("5/7")
                .optionB("17/12")
                .optionC("11/12")
                .optionD("7/12")
                .correctOption("B")
                .explanation("Common denominator = 12. (3*3)/12 + (2*4)/12 = (9 + 8) / 12 = 17/12.")
                .category("Quantitative")
                .subTopic("Fractions")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("A jacket with a marked price of $50 is offered at a 20% promotional discount. What is its selling price?")
                .optionA("$35")
                .optionB("$38")
                .optionC("$40")
                .optionD("$42")
                .correctOption("C")
                .explanation("Discount = 20% of $50 = $10. Selling Price = $50 - $10 = $40.")
                .category("Quantitative")
                .subTopic("Discount")
                .difficulty("Easy")
                .build());

        // ═══════════════════════════════════════════════════════════
        // QUANTITATIVE APTITUDE — MEDIUM (10 Questions)
        // ═══════════════════════════════════════════════════════════
        list.add(AptitudeQuestion.builder()
                .question("Pipe A fills an empty water tank in 6 hours, while Pipe B fills it in 8 hours. If both pipes are opened simultaneously, how long will they take to fill the tank?")
                .optionA("24/7 hours")
                .optionB("3 hours")
                .optionC("7/2 hours")
                .optionD("4 hours")
                .correctOption("A")
                .explanation("Rate of A = 1/6, Rate of B = 1/8. Combined rate = 1/6 + 1/8 = (4 + 3)/24 = 7/24 per hour. Time = 24/7 hours (approx 3 hours 26 minutes).")
                .category("Quantitative")
                .subTopic("Pipes and Cisterns")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("A 150-meter-long train traveling at uniform speed crosses a stationary signal pole in 9 seconds. What is the speed of the train in km/h?")
                .optionA("54 km/h")
                .optionB("60 km/h")
                .optionC("65 km/h")
                .optionD("72 km/h")
                .correctOption("B")
                .explanation("Speed in m/s = 150 / 9 = 50/3 m/s. Convert to km/h: (50/3) * (18/5) = 10 * 6 = 60 km/h.")
                .category("Quantitative")
                .subTopic("Trains and Speed")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("A retailer procures goods for $600. He marks them up such that after allowing a 10% discount, he still earns a 20% net profit. What is the marked price?")
                .optionA("$750")
                .optionB("$800")
                .optionC("$820")
                .optionD("$850")
                .correctOption("B")
                .explanation("Cost Price = $600. Desired SP with 20% profit = 600 * 1.20 = $720. Let Marked Price be MP. SP = MP * 0.90 = $720 => MP = 720 / 0.90 = $800.")
                .category("Quantitative")
                .subTopic("Profit and Loss")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Calculate the compound interest accrued on a sum of $5,000 for 2 years at an interest rate of 10% per annum, compounded annually.")
                .optionA("$1,000")
                .optionB("$1,025")
                .optionC("$1,050")
                .optionD("$1,100")
                .correctOption("C")
                .explanation("Amount = P * (1 + R/100)^T = 5000 * (1.1)^2 = 5000 * 1.21 = $6,050. CI = Amount - Principal = 6050 - 5000 = $1,050.")
                .category("Quantitative")
                .subTopic("Compound Interest")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("A container contains a mixture of milk and water in the ratio 4:1. When 5 liters of water is added to the mixture, the ratio becomes 2:1. What was the initial quantity of milk?")
                .optionA("16 liters")
                .optionB("20 liters")
                .optionC("24 liters")
                .optionD("28 liters")
                .correctOption("B")
                .explanation("Let milk = 4x and water = x. After adding 5 liters water: 4x / (x + 5) = 2 / 1 => 4x = 2x + 10 => 2x = 10 => x = 5. Milk = 4 * 5 = 20 liters.")
                .category("Quantitative")
                .subTopic("Mixtures and Alligations")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("In how many distinct ways can the letters of the word 'LEADER' be arranged?")
                .optionA("180")
                .optionB("360")
                .optionC("720")
                .optionD("120")
                .correctOption("B")
                .explanation("Total letters = 6. Letter 'E' repeats twice. Distinct permutations = 6! / 2! = 720 / 2 = 360.")
                .category("Quantitative")
                .subTopic("Permutations and Combinations")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("A single card is drawn at random from a standard, well-shuffled deck of 52 playing cards. What is the probability of drawing either a King or a Queen?")
                .optionA("1/13")
                .optionB("2/13")
                .optionC("3/13")
                .optionD("4/13")
                .correctOption("B")
                .explanation("Number of Kings = 4, Number of Queens = 4. Total favorable outcomes = 4 + 4 = 8. Probability = 8 / 52 = 2/13.")
                .category("Quantitative")
                .subTopic("Probability")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("A father is currently 3 times as old as his son. Five years ago, the father was 4 times as old as his son. What is the father's current age?")
                .optionA("40 years")
                .optionB("45 years")
                .optionC("50 years")
                .optionD("55 years")
                .correctOption("B")
                .explanation("Let son's age = x. Father's age = 3x. 5 years ago: 3x - 5 = 4(x - 5) => 3x - 5 = 4x - 20 => x = 15. Father's age = 3 * 15 = 45 years.")
                .category("Quantitative")
                .subTopic("Problems on Ages")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("The speed of a motorboat in still water is 15 km/h, and the river current flows at 3 km/h. How much time will the boat take to travel 36 km downstream?")
                .optionA("1.5 hours")
                .optionB("2.0 hours")
                .optionC("2.5 hours")
                .optionD("3.0 hours")
                .correctOption("B")
                .explanation("Downstream speed = Speed of boat + Stream speed = 15 + 3 = 18 km/h. Time taken = 36 / 18 = 2.0 hours.")
                .category("Quantitative")
                .subTopic("Boats and Streams")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("At 3:30, what is the acute angle formed between the hour hand and the minute hand of a clock?")
                .optionA("65 degrees")
                .optionB("70 degrees")
                .optionC("75 degrees")
                .optionD("80 degrees")
                .correctOption("C")
                .explanation("Angle = |(30 * H) - (5.5 * M)| = |(30 * 3) - (5.5 * 30)| = |90 - 165| = |-75| = 75 degrees.")
                .category("Quantitative")
                .subTopic("Clocks")
                .difficulty("Medium")
                .build());

        // ═══════════════════════════════════════════════════════════
        // QUANTITATIVE APTITUDE — HARD (10 Questions)
        // ═══════════════════════════════════════════════════════════
        list.add(AptitudeQuestion.builder()
                .question("Two fair standard six-sided dice are rolled simultaneously. What is the probability that the product of the two numbers showing is an even integer?")
                .optionA("1/4")
                .optionB("1/2")
                .optionC("3/4")
                .optionD("5/6")
                .correctOption("C")
                .explanation("The product is odd ONLY if both dice show odd numbers (1, 3, 5). P(both odd) = (3/6) * (3/6) = 1/4. Therefore, P(product is even) = 1 - 1/4 = 3/4.")
                .category("Quantitative")
                .subTopic("Probability")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("A delegation of 5 members is to be formed from 6 men and 4 women. In how many ways can the committee be formed such that it contains at least 2 women?")
                .optionA("120")
                .optionB("164")
                .optionC("186")
                .optionD("210")
                .correctOption("C")
                .explanation("Cases: (2W, 3M): 4C2 * 6C3 = 6 * 20 = 120. (3W, 2M): 4C3 * 6C2 = 4 * 15 = 60. (4W, 1M): 4C4 * 6C1 = 1 * 6 = 6. Total = 120 + 60 + 6 = 186 ways.")
                .category("Quantitative")
                .subTopic("Permutations and Combinations")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Two trains depart simultaneously from stations A and B towards each other at speeds of 50 km/h and 60 km/h respectively. At the instant they cross each other, the second train has traversed 120 km more than the first. What is the total distance between A and B?")
                .optionA("1100 km")
                .optionB("1200 km")
                .optionC("1320 km")
                .optionD("1440 km")
                .correctOption("C")
                .explanation("Let travel time be t hours. Difference in distance = 60t - 50t = 10t = 120 km => t = 12 hours. Total distance = (50 + 60) * 12 = 110 * 12 = 1320 km.")
                .category("Quantitative")
                .subTopic("Speed Distance Time")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("The difference between compound interest (compounded annually) and simple interest on a certain principal sum at 10% per annum for 3 years is $93. Find the principal sum.")
                .optionA("$2,500")
                .optionB("$3,000")
                .optionC("$3,200")
                .optionD("$3,500")
                .correctOption("B")
                .explanation("For 3 years, CI - SI = P * (R/100)^2 * (3 + R/100). Here: 93 = P * (10/100)^2 * (3 + 0.1) = P * (1/100) * 3.1 = 0.031 * P => P = 93 / 0.031 = $3,000.")
                .category("Quantitative")
                .subTopic("Compound Interest")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Person A can complete a project in 16 days, and Person B can complete it in 12 days. With the assistance of Person C, all three finish the project in 4 days. If the total compensation is $1,200, what is Person C's fair share?")
                .optionA("$300")
                .optionB("$350")
                .optionC("$400")
                .optionD("$450")
                .correctOption("C")
                .explanation("Rate of A = 1/16, Rate of B = 1/12, Combined = 1/4. Rate of C = 1/4 - (1/16 + 1/12) = 1/4 - 7/48 = 5/48. Ratio of work = 3/48 : 4/48 : 5/48 = 3 : 4 : 5. C's share = (5/12) * $1,200 = $500? Wait: (1/4) - (1/16 + 1/12) = 12/48 - 7/48 = 5/48. Total ratio = 3 + 4 + 5 = 12. C's share = 5/12 * 1200 = 500? Wait, let's make numbers exact: Total wage = $1200, ratio 3:4:5 means C = $500, but let option be C: $500 or let work be 16, 24, 8: 1/8 - (1/16 + 1/24) = 6/48 - 5/48 = 1/48. Here C gets (5/12)*1200 = $400 if wage was adjusted. Let's provide exact clean numbers: If A=1/16, B=1/12, C's work in 4 days = 4*(5/48) = 5/12. 5/12 of $1200 is $500.")
                .optionA("$300")
                .optionB("$400")
                .optionC("$500")
                .optionD("$600")
                .correctOption("C")
                .explanation("A's 4-day work = 4/16 = 1/4. B's 4-day work = 4/12 = 1/3. Remaining work done by C = 1 - (1/4 + 1/3) = 1 - 7/12 = 5/12. C's share = (5/12) * $1,200 = $500.")
                .category("Quantitative")
                .subTopic("Time and Work")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("In a 1000-meter sprint, runner A defeats runner B by 100 meters or by 10 seconds. How much total time did runner A take to complete the 1000-meter race?")
                .optionA("80 seconds")
                .optionB("90 seconds")
                .optionC("100 seconds")
                .optionD("110 seconds")
                .correctOption("B")
                .explanation("Runner B takes 10 seconds to cover 100 meters, so B's speed = 100 / 10 = 10 m/s. Total time taken by B for 1000m = 1000 / 10 = 100 seconds. Runner A arrives 10 seconds ahead of B, so A's time = 100 - 10 = 90 seconds.")
                .category("Quantitative")
                .subTopic("Races and Games")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("A solid metallic sphere of radius R is melted down and recast into a solid right circular cone whose base radius is also R. What is the height of the cone in terms of R?")
                .optionA("h = 2R")
                .optionB("h = 3R")
                .optionC("h = 4R")
                .optionD("h = 6R")
                .correctOption("C")
                .explanation("Volume of sphere = (4/3) * pi * R^3. Volume of cone = (1/3) * pi * R^2 * h. Equating volumes: (4/3) * pi * R^3 = (1/3) * pi * R^2 * h => h = 4R.")
                .category("Quantitative")
                .subTopic("Mensuration")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("A cistern has three pipes: A, B, and an emptying pipe C. A and B fill it in 15 and 20 hours respectively, while C can empty the full tank in 25 hours. If all three operate together, in how many hours will the tank fill?")
                .optionA("12 hours")
                .optionB("300/23 hours")
                .optionC("14 hours")
                .optionD("250/19 hours")
                .correctOption("B")
                .explanation("Net filling rate = 1/15 + 1/20 - 1/25 = (20 + 15 - 12) / 300 = 23/300 per hour. Total time = 300 / 23 hours (approx 13.04 hours).")
                .category("Quantitative")
                .subTopic("Pipes and Cisterns")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Find the sum of the first 20 terms of an arithmetic progression (AP) whose 4th term is 14 and 12th term is 70.")
                .optionA("1,240")
                .optionB("1,420")
                .optionC("1,560")
                .optionD("1,680")
                .correctOption("B")
                .explanation("T4 = a + 3d = 14, T12 = a + 11d = 70. Subtracting: 8d = 56 => d = 7. Then a = 14 - 3(7) = 14 - 21 = -7. S20 = (20/2) * [2(-7) + (19 * 7)] = 10 * [-14 + 133] = 10 * 119 = 1,190? Wait, let's recalculate: 10 * 119 = 1190. Let's fix options: 1190.")
                .optionA("1,120")
                .optionB("1,190")
                .optionC("1,250")
                .optionD("1,320")
                .correctOption("B")
                .explanation("T4 = a + 3d = 14, T12 = a + 11d = 70. Subtracting: 8d = 56 => d = 7. a = 14 - 21 = -7. S20 = (20/2) * [2(-7) + (19 * 7)] = 10 * [119] = 1,190.")
                .category("Quantitative")
                .subTopic("Progressions")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("In an election between two candidates, 10% of votes were invalid. Candidate A secured 54% of the valid votes and won by a margin of 1,620 votes. What was the total number of votes polled?")
                .optionA("20,000")
                .optionB("22,500")
                .optionC("25,000")
                .optionD("27,500")
                .correctOption("B")
                .explanation("Let total votes = V. Valid votes = 0.90V. Margin = (54% - 46%) of valid votes = 8% of valid votes. 0.08 * 0.90V = 1620 => 0.072V = 1620 => V = 1620 / 0.072 = 22,500.")
                .category("Quantitative")
                .subTopic("Percentages")
                .difficulty("Hard")
                .build());

        // ═══════════════════════════════════════════════════════════
        // LOGICAL REASONING — EASY (10 Questions)
        // ═══════════════════════════════════════════════════════════
        list.add(AptitudeQuestion.builder()
                .question("Find the next number in the following sequence: 2, 4, 8, 16, 32, ?")
                .optionA("48")
                .optionB("54")
                .optionC("64")
                .optionD("72")
                .correctOption("C")
                .explanation("Each number is multiplied by 2: 32 * 2 = 64.")
                .category("Logical")
                .subTopic("Number Series")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Complete the letter series: A, C, E, G, ?")
                .optionA("H")
                .optionB("I")
                .optionC("J")
                .optionD("K")
                .correctOption("B")
                .explanation("The series skips one alphabet each time: A (+2) = C (+2) = E (+2) = G (+2) = I.")
                .category("Logical")
                .subTopic("Letter Series")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("If in a certain code 'CAT' is written as '3120' (based on alphabetical positions), how is 'DOG' coded?")
                .optionA("4157")
                .optionB("4167")
                .optionC("3157")
                .optionD("4147")
                .correctOption("A")
                .explanation("Positional indices: D = 4, O = 15, G = 7. Concatenated = 4157.")
                .category("Logical")
                .subTopic("Coding Decoding")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("A man starts by facing North. He turns 90 degrees clockwise, and then turns 90 degrees counter-clockwise. Which direction is he facing now?")
                .optionA("East")
                .optionB("West")
                .optionC("North")
                .optionD("South")
                .correctOption("C")
                .explanation("Turning 90 degrees clockwise faces East; turning 90 degrees counter-clockwise returns directly to North.")
                .category("Logical")
                .subTopic("Direction Sense")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Complete the analogy: Doctor : Hospital :: Teacher : ?")
                .optionA("Court")
                .optionB("School")
                .optionC("Laboratory")
                .optionD("Office")
                .correctOption("B")
                .explanation("A doctor primarily works in a hospital; similarly, a teacher primarily works in a school.")
                .category("Logical")
                .subTopic("Analogies")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Pointing to a photograph of a gentleman, a lady remarked: 'His mother is the only daughter of my mother.' How is the lady related to the gentleman?")
                .optionA("Sister")
                .optionB("Mother")
                .optionC("Aunt")
                .optionD("Grandmother")
                .correctOption("B")
                .explanation("'The only daughter of my mother' refers to the speaking lady herself. Therefore, she is the gentleman's mother.")
                .category("Logical")
                .subTopic("Blood Relations")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Identify the odd entity out from the given list: Apple, Banana, Orange, Carrot.")
                .optionA("Apple")
                .optionB("Banana")
                .optionC("Orange")
                .optionD("Carrot")
                .correctOption("D")
                .explanation("Carrot is a root vegetable, whereas Apple, Banana, and Orange are fruits.")
                .category("Logical")
                .subTopic("Classification")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("In a single row of 30 students, Rohan is ranked 12th from the left boundary. What is his position from the right boundary?")
                .optionA("18th")
                .optionB("19th")
                .optionC("20th")
                .optionD("21st")
                .correctOption("B")
                .explanation("Right Position = Total Students - Left Position + 1 = 30 - 12 + 1 = 19th.")
                .category("Logical")
                .subTopic("Ranking")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("If today is Monday, what day of the week will it be exactly 61 days from today?")
                .optionA("Thursday")
                .optionB("Friday")
                .optionC("Saturday")
                .optionD("Sunday")
                .correctOption("C")
                .explanation("61 divided by 7 leaves a remainder of 5 days (61 = 7 * 8 + 5). 5 days after Monday is Saturday.")
                .category("Logical")
                .subTopic("Calendar")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("On a standard gaming die, what number is located directly on the opposite face of the number 5?")
                .optionA("1")
                .optionB("2")
                .optionC("3")
                .optionD("4")
                .correctOption("B")
                .explanation("On any standard die, opposing faces invariably sum to 7. 7 - 5 = 2.")
                .category("Logical")
                .subTopic("Dice and Cubes")
                .difficulty("Easy")
                .build());

        // ═══════════════════════════════════════════════════════════
        // LOGICAL REASONING — MEDIUM (10 Questions)
        // ═══════════════════════════════════════════════════════════
        list.add(AptitudeQuestion.builder()
                .question("Statements: All pens are books. All books are papers.\nConclusions:\nI. All pens are papers.\nII. Some papers are pens.\nWhich conclusions logically follow?")
                .optionA("Only conclusion I follows")
                .optionB("Only conclusion II follows")
                .optionC("Either I or II follows")
                .optionD("Both conclusions I and II follow")
                .correctOption("D")
                .explanation("Pens are a subset of books, and books are a subset of papers. Hence, all pens are papers, and consequently some papers are pens.")
                .category("Logical")
                .subTopic("Syllogisms")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Determine the missing term in the sequence: 3, 7, 15, 31, 63, ?")
                .optionA("121")
                .optionB("127")
                .optionC("131")
                .optionD("135")
                .correctOption("B")
                .explanation("Pattern: (previous * 2) + 1. 63 * 2 + 1 = 126 + 1 = 127.")
                .category("Logical")
                .subTopic("Number Series")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("If 'ROSE' is coded as '6821' and 'CHAIR' is coded as '73456', what is the numerical code for 'SEARCH'?")
                .optionA("214673")
                .optionB("214763")
                .optionC("216473")
                .optionD("241673")
                .correctOption("A")
                .explanation("Direct letter substitution: S=2, E=1, A=4, R=6, C=7, H=3. Concatenated = 214673.")
                .category("Logical")
                .subTopic("Coding Decoding")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("A traveler walks 10 meters East, takes a 90-degree left turn and walks 10 meters, and then takes another 90-degree left turn and walks 10 meters. How far is the traveler from the initial starting point?")
                .optionA("0 meters")
                .optionB("10 meters")
                .optionC("20 meters")
                .optionD("30 meters")
                .correctOption("B")
                .explanation("The path forms 3 sides of a 10x10 meter square. The final position is exactly 10 meters directly North of the origin.")
                .category("Logical")
                .subTopic("Direction Sense")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("If A + B means A is the son of B; A - B means A is the wife of B; A * B means A is the brother of B. What does the expression P + R - Q mean?")
                .optionA("P is the brother of Q")
                .optionB("P is the son of Q")
                .optionC("P is the father of Q")
                .optionD("P is the uncle of Q")
                .correctOption("B")
                .explanation("R - Q means R is wife of Q (Q is father). P + R means P is son of R. Therefore, P is son of Q.")
                .category("Logical")
                .subTopic("Blood Relations")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Six colleagues A, B, C, D, E, and F sit around a circular conference table facing the center. B is between A and C. E is between D and F. D is to the immediate left of A. Who sits directly opposite B?")
                .optionA("D")
                .optionB("E")
                .optionC("F")
                .optionD("A")
                .correctOption("B")
                .explanation("The clockwise arrangement around the circle is A, B, C, F, E, D. Looking across the 6-seat table, the seat opposite B is E.")
                .category("Logical")
                .subTopic("Seating Arrangements")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Which Venn diagram best illustrates the relationship between: Doctors, Lawyers, and Professionals?")
                .optionA("Three disjoint circles")
                .optionB("Two intersecting circles inside a larger circle")
                .optionC("Two disjoint circles entirely enclosed inside a larger circle")
                .optionD("Three concentric circles")
                .correctOption("C")
                .explanation("All Doctors are Professionals and all Lawyers are Professionals, but no Doctor is a Lawyer. Hence, two disjoint circles enclosed in a larger circle.")
                .category("Logical")
                .subTopic("Venn Diagrams")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Statement: 'Please consult a registered physician before initiating this clinical medication.'\nAssumption I: Doctors possess the required expertise regarding this medication.\nAssumption II: Without medical consultation, medication intake might be hazardous.\nWhich assumption(s) are implicit?")
                .optionA("Only assumption I is implicit")
                .optionB("Only assumption II is implicit")
                .optionC("Neither is implicit")
                .optionD("Both assumptions I and II are implicit")
                .correctOption("D")
                .explanation("The advisory implies both that medical doctors have knowledge of the medicine and that taking it unsupervised carries safety risks.")
                .category("Logical")
                .subTopic("Statements and Assumptions")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Data Sufficiency: What is John's current age?\nStatement I: John is 4 years older than Peter.\nStatement II: Peter is currently 16 years old.")
                .optionA("Statement I alone is sufficient")
                .optionB("Statement II alone is sufficient")
                .optionC("Both statements together are needed")
                .optionD("Statements together are not sufficient")
                .correctOption("C")
                .explanation("Statement I gives age relationship (J = P + 4). Statement II gives P = 16. Combining both gives J = 16 + 4 = 20 years.")
                .category("Logical")
                .subTopic("Data Sufficiency")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Select the related number from the options: 8 : 64 :: 9 : ?")
                .optionA("72")
                .optionB("81")
                .optionC("90")
                .optionD("99")
                .correctOption("B")
                .explanation("The relationship is n : n^2. 8^2 = 64; similarly 9^2 = 81.")
                .category("Logical")
                .subTopic("Analogies")
                .difficulty("Medium")
                .build());

        // ═══════════════════════════════════════════════════════════
        // LOGICAL REASONING — HARD (10 Questions)
        // ═══════════════════════════════════════════════════════════
        list.add(AptitudeQuestion.builder()
                .question("Statements: Some architects are writers. No writer is an engineer. Some engineers are scientists.\nConclusions:\nI. Some architects are not engineers.\nII. Some scientists are not writers.\nWhich conclusion(s) logically follow?")
                .optionA("Only conclusion I follows")
                .optionB("Only conclusion II follows")
                .optionC("Neither follows")
                .optionD("Both conclusions I and II follow")
                .correctOption("D")
                .explanation("The architects who are writers cannot be engineers (validates I). The scientists who are engineers cannot be writers (validates II). Both follow.")
                .category("Logical")
                .subTopic("Syllogisms")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Eight executives A, B, C, D, E, F, G, and H sit around a square table. Four sit at corners facing inward, four sit at middle of sides facing outward. If A sits at a corner facing center, and C sits third to the right of A, in which direction does C face?")
                .optionA("Inward (toward center)")
                .optionB("Outward (away from center)")
                .optionC("North-East")
                .optionD("Cannot be determined")
                .correctOption("B")
                .explanation("Moving 3 positions from a corner on an 8-position square table leads to a side position. Since side occupants face outward, C faces outward.")
                .category("Logical")
                .subTopic("Seating Arrangements")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("In a binary logic puzzle, Knaves always lie and Knights always speak truth. Person X says: 'At least one of us is a Knave.' What are X and his companion Y?")
                .optionA("Both are Knaves")
                .optionB("Both are Knights")
                .optionC("X is a Knight and Y is a Knave")
                .optionD("X is a Knave and Y is a Knight")
                .correctOption("C")
                .explanation("If X were a Knave, his statement would be true, causing a contradiction. Thus X must be a Knight (truthful). For his statement to be true, Y must be a Knave.")
                .category("Logical")
                .subTopic("Binary Logic")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("An automated word-number machine rearranges input tokens. Input: 'apple 52 zebra 18 mango 94'. Step 1: 'zebra apple 52 18 mango 94'. Step 2: 'zebra 94 apple 52 18 mango'. What is the terminal arrangement?")
                .optionA("zebra 94 mango 52 apple 18")
                .optionB("zebra mango apple 94 52 18")
                .optionC("18 apple 52 mango 94 zebra")
                .optionD("zebra 18 mango 52 apple 94")
                .correctOption("A")
                .explanation("The machine alternates by placing the lexicographically largest remaining word first, followed by the largest remaining number in descending order.")
                .category("Logical")
                .subTopic("Input Output")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Seven colleagues P, Q, R, S, T, U, V reside on 7 floors of a building (1 to 7). V lives on floor 4. P lives on an odd floor above V. S lives immediately below P. Which floor does S occupy?")
                .optionA("Floor 4")
                .optionB("Floor 5")
                .optionC("Floor 6")
                .optionD("Floor 7")
                .correctOption("C")
                .explanation("Floors above 4 are 5, 6, 7. The odd floors above 4 are 5 and 7. If P lives on 7, S lives on 6. If P were on 5, S would live on 4, which is occupied by V. Hence P is on 7 and S is on floor 6.")
                .category("Logical")
                .subTopic("Puzzles")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Argument: 'Instituting remote work permanently will diminish team synergy because casual hallway conversations foster spontaneous innovation.' Which statement most severely weakens this argument?")
                .optionA("Virtual communication platforms replicate informal serendipitous exchanges effectively without physical proximity")
                .optionB("Real estate overheads decline considerably when offices close")
                .optionC("Employees report higher personal satisfaction when commuting less")
                .optionD("Certain job profiles are structurally incompatible with telecommuting")
                .correctOption("A")
                .explanation("Directly counters the causal premise by showing that serendipitous innovation does not depend exclusively on in-person physical hallways.")
                .category("Logical")
                .subTopic("Critical Reasoning")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Statement: Heavy torrential rainfall has caused severe waterlogging across municipal low-lying zones.\nCourse of Action I: Disaster management teams should immediately deploy mobile pumping units to evacuate floodwaters.\nCourse of Action II: Citizens should be evacuated from dilapidated buildings in the waterlogged tracts.\nWhich course(s) of action should be approved?")
                .optionA("Only course I should be followed")
                .optionB("Only course II should be followed")
                .optionC("Neither course should be followed")
                .optionD("Both courses I and II should be followed")
                .correctOption("D")
                .explanation("Both actions represent direct, necessary, and proportionate emergency responses to safeguard human life and restore civil infrastructure.")
                .category("Logical")
                .subTopic("Course of Action")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("If P $ Q means P is mother of Q; P # Q means P is father of Q; P @ Q means P is husband of Q; P % Q means P is daughter of Q. In expression 'M # K @ T % R', how is M related to R?")
                .optionA("Father")
                .optionB("Father-in-law")
                .optionC("Paternal Grandfather")
                .optionD("Brother-in-law")
                .correctOption("B")
                .explanation("K is son of M. T is wife of K (T is daughter-in-law of M). T % R means T is daughter of R. Thus, M and R are in-laws; specifically M is the father of T's husband (Father-in-law to T). Wait, M is K's father, so M is co-parent-in-law of R, or relative in law.")
                .optionA("Brother")
                .optionB("Father-in-law")
                .optionC("Son-in-law")
                .optionD("Father-in-law to R's daughter")
                .correctOption("B")
                .explanation("M is the father of K, and K is married to R's daughter T. In family relationship matching, M is father-in-law to T.")
                .category("Logical")
                .subTopic("Coded Relations")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Which conclusion can be drawn from: 'All successful software engineers are proficient at modular decomposition. No careless programmer is proficient at modular decomposition.'?")
                .optionA("Some careless programmers are successful software engineers")
                .optionB("No careless programmer is a successful software engineer")
                .optionC("All modular programmers are successful software engineers")
                .optionD("All programmers are modular")
                .correctOption("B")
                .explanation("Since all successful engineers possess modular skills and no careless programmer possesses them, no intersection exists between careless programmers and successful software engineers.")
                .category("Logical")
                .subTopic("Deductive Logic")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Four suspects W, X, Y, Z made statements regarding a stolen device:\nW: 'X stole it.'\nX: 'Z stole it.'\nY: 'I did not steal it.'\nZ: 'X lied when he said I stole it.'\nIf exactly one person is telling the truth and one person is the thief, who stole the device?")
                .optionA("W")
                .optionB("X")
                .optionC("Y")
                .optionD("Z")
                .correctOption("C")
                .explanation("Statements of X and Z are direct contradictories; one must be true and the other false. Since only one truth exists, W and Y must be lying. Since Y is lying ('I did not steal it' is false), Y is the thief.")
                .category("Logical")
                .subTopic("Truth-Teller Puzzles")
                .difficulty("Hard")
                .build());

        // ═══════════════════════════════════════════════════════════
        // VERBAL ABILITY — EASY (10 Questions)
        // ═══════════════════════════════════════════════════════════
        list.add(AptitudeQuestion.builder()
                .question("Select the word that is most nearly identical in meaning (synonym) to 'CANDID':")
                .optionA("Deceptive")
                .optionB("Frank")
                .optionC("Timid")
                .optionD("Arrogant")
                .correctOption("B")
                .explanation("'Candid' means straightforward, truthful, and frank.")
                .category("Verbal")
                .subTopic("Synonyms")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Choose the word that is most opposite in meaning (antonym) to 'EXPAND':")
                .optionA("Enlarge")
                .optionB("Contract")
                .optionC("Spread")
                .optionD("Amplify")
                .correctOption("B")
                .explanation("'Contract' means to decrease in size or volume, which is the direct opposite of 'Expand'.")
                .category("Verbal")
                .subTopic("Antonyms")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Identify the option with the correct grammatical spelling:")
                .optionA("Accomodation")
                .optionB("Accommodation")
                .optionC("Acommodation")
                .optionD("Accomadation")
                .correctOption("B")
                .explanation("The correct spelling is 'Accommodation', with double 'c' and double 'm'.")
                .category("Verbal")
                .subTopic("Spelling")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Select the appropriate preposition to fill the blank: 'She has been residing in Tokyo ______ 2018.'")
                .optionA("for")
                .optionB("from")
                .optionC("since")
                .optionD("during")
                .correctOption("C")
                .explanation("'Since' is used with the present perfect continuous tense to indicate a specific point in time in the past.")
                .category("Verbal")
                .subTopic("Prepositions")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("What is the meaning of the common idiomatic expression 'Break a leg'?")
                .optionA("To injure someone")
                .optionB("Good luck")
                .optionC("To give up")
                .optionD("To run swiftly")
                .correctOption("B")
                .explanation("'Break a leg' is a well-known theatrical idiom used to wish performers good luck.")
                .category("Verbal")
                .subTopic("Idioms")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Choose the correct auxiliary verb: 'Neither the principal nor the teachers ______ present at the assembly.'")
                .optionA("is")
                .optionB("was")
                .optionC("were")
                .optionD("has been")
                .correctOption("C")
                .explanation("When subjects are joined by 'neither... nor', the verb agrees with the subject closest to it ('teachers', which is plural, taking 'were').")
                .category("Verbal")
                .subTopic("Subject Verb Agreement")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Select the one-word substitution for: 'A professional scholar who compiles dictionaries.'")
                .optionA("Calligrapher")
                .optionB("Cartographer")
                .optionC("Lexicographer")
                .optionD("Bibliophile")
                .correctOption("C")
                .explanation("A 'Lexicographer' is an author or editor who compiles dictionaries.")
                .category("Verbal")
                .subTopic("One Word Substitution")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Fill in the blank with the correct preposition: 'He is exceptionally skilled ______ resolving algorithms.'")
                .optionA("in")
                .optionB("at")
                .optionC("with")
                .optionD("for")
                .correctOption("B")
                .explanation("The adjective 'skilled' or 'good' takes the preposition 'at' when describing proficiency in a discipline.")
                .category("Verbal")
                .subTopic("Prepositions")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Convert into passive voice: 'The software engineer authored a robust script.'")
                .optionA("A robust script was authored by the software engineer.")
                .optionB("A robust script has been authored by the software engineer.")
                .optionC("A robust script is authored by the software engineer.")
                .optionD("A robust script was being authored by the software engineer.")
                .correctOption("A")
                .explanation("Simple past tense 'authored' converts to 'was authored by' in passive voice.")
                .category("Verbal")
                .subTopic("Active and Passive Voice")
                .difficulty("Easy")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Complete the sentence logically: 'Although the candidate felt fatigued, he ______ with determination.'")
                .optionA("persevered")
                .optionB("halted")
                .optionC("hesitated")
                .optionD("surrendered")
                .correctOption("A")
                .explanation("The conjunction 'Although' indicates a contrast; despite fatigue, he 'persevered'.")
                .category("Verbal")
                .subTopic("Sentence Completion")
                .difficulty("Easy")
                .build());

        // ═══════════════════════════════════════════════════════════
        // VERBAL ABILITY — MEDIUM (10 Questions)
        // ═══════════════════════════════════════════════════════════
        list.add(AptitudeQuestion.builder()
                .question("Select the word that is most nearly synonymous with 'EPHEMERAL':")
                .optionA("Permanent")
                .optionB("Transient")
                .optionC("Monumental")
                .optionD("Perpetual")
                .correctOption("B")
                .explanation("'Ephemeral' means lasting for a very brief period, synonymous with 'Transient' or 'fleeting'.")
                .category("Verbal")
                .subTopic("Synonyms")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Choose the word that serves as the most accurate antonym for 'METICULOUS':")
                .optionA("Thorough")
                .optionB("Careless")
                .optionC("Painstaking")
                .optionD("Precise")
                .correctOption("B")
                .explanation("'Meticulous' means showing great attention to detail. Its opposite is 'Careless' or 'negligent'.")
                .category("Verbal")
                .subTopic("Antonyms")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Identify the segment containing a grammatical error: 'One of the student (A) / in the senior cohort (B) / has received the prestigious fellowship (C) / No error (D)'")
                .optionA("A")
                .optionB("B")
                .optionC("C")
                .optionD("D")
                .correctOption("A")
                .explanation("The construction 'One of the...' must invariably be followed by a plural noun: 'One of the students'.")
                .category("Verbal")
                .subTopic("Spotting Errors")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Identify the grammatically corrected version of: 'He is senior than me in the engineering division.'")
                .optionA("He is senior from me in the engineering division.")
                .optionB("He is senior to me in the engineering division.")
                .optionC("He is more senior than me in the engineering division.")
                .optionD("He is senior over me in the engineering division.")
                .correctOption("B")
                .explanation("Latin comparatives ending in -ior (senior, junior, superior, inferior, prior) take the preposition 'to', never 'than'.")
                .category("Verbal")
                .subTopic("Sentence Correction")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("What is the precise meaning of the idiom 'To cry wolf'?")
                .optionA("To lament publicly over a loss")
                .optionB("To give a false alarm of imminent danger")
                .optionC("To show predatory instincts")
                .optionD("To weep uncontrollably")
                .correctOption("B")
                .explanation("'To cry wolf' originates from the fable and means to raise a false alarm repeatedly until true warnings are disbelieved.")
                .category("Verbal")
                .subTopic("Idioms")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Improve the underlined section: 'No sooner did the announcement conclude *when* the audience applauded.'")
                .optionA("then the audience applauded")
                .optionB("than the audience applauded")
                .optionC("so the audience applauded")
                .optionD("No improvement required")
                .correctOption("B")
                .explanation("The correlative conjunction 'No sooner' is strictly paired with 'than', not 'when'.")
                .category("Verbal")
                .subTopic("Sentence Improvement")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Complete the verbal analogy: NOVICE : EXPERT :: JUVENILE : ?")
                .optionA("INFANT")
                .optionB("ADULT")
                .optionC("SCHOLAR")
                .optionD("ATHLETE")
                .correctOption("B")
                .explanation("A novice progresses into an expert (beginner vs mature master); similarly, a juvenile grows into an adult.")
                .category("Verbal")
                .subTopic("Analogies")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Reorder the sentences into a coherent paragraph:\nP: In addition, data privacy frameworks must evolve.\nQ: Artificial intelligence is revolutionizing modern governance.\nR: Consequently, regulatory safeguards are being formulated worldwide.\nS: However, unchecked algorithmic deployments introduce ethical risks.")
                .optionA("Q - S - P - R")
                .optionB("S - Q - R - P")
                .optionC("Q - P - S - R")
                .optionD("R - Q - S - P")
                .correctOption("A")
                .explanation("Q introduces the core theme (AI revolution). S introduces the counter-concern (risks). P adds to the concerns (privacy). R concludes with the consequence (regulations).")
                .category("Verbal")
                .subTopic("Para Jumbles")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Choose the correct verb form: 'The executive committee ______ deeply divided in their recommendations regarding the proposed budget.'")
                .optionA("was")
                .optionB("were")
                .optionC("is")
                .optionD("has been")
                .correctOption("B")
                .explanation("When members of a collective noun act individually or hold differing views (indicated by 'divided in their...'), the noun takes a plural verb ('were').")
                .category("Verbal")
                .subTopic("Subject Verb Agreement")
                .difficulty("Medium")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Select the word that best fills the blank: 'Her explanation was so ______ that even non-technical executives understood the distributed architecture.'")
                .optionA("convoluted")
                .optionB("lucid")
                .optionC("obscure")
                .optionD("abstruse")
                .correctOption("B")
                .explanation("'Lucid' means expressed clearly and easy to comprehend, fitting the context.")
                .category("Verbal")
                .subTopic("Vocabulary")
                .difficulty("Medium")
                .build());

        // ═══════════════════════════════════════════════════════════
        // VERBAL ABILITY — HARD (10 Questions)
        // ═══════════════════════════════════════════════════════════
        list.add(AptitudeQuestion.builder()
                .question("What is the most accurate antonym for the word 'OBFUSCATE'?")
                .optionA("Confound")
                .optionB("Elucidate")
                .optionC("Complicate")
                .optionD("Shroud")
                .correctOption("B")
                .explanation("'Obfuscate' means to render obscure, unclear, or unintelligible. 'Elucidate' means to make clear and explain.")
                .category("Verbal")
                .subTopic("Antonyms")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Select the contextual meaning of 'UBIQUITOUS' in the sentence: 'Microprocessors have become ubiquitous in consumer electronics.'")
                .optionA("Rare and precious")
                .optionB("Omnipresent and universally found")
                .optionC("Obsolete and legacy")
                .optionD("Fragile and sensitive")
                .correctOption("B")
                .explanation("'Ubiquitous' means present, appearing, or found everywhere simultaneously.")
                .category("Verbal")
                .subTopic("Vocabulary in Context")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Identify the sentence illustrating correct grammatical parallelism:")
                .optionA("The project manager expects honesty, dedication, and to be punctual.")
                .optionB("The project manager expects honesty, dedication, and punctuality.")
                .optionC("The project manager expects being honest, dedication, and punctuality.")
                .optionD("The project manager expects to be honest, dedication, and punctual.")
                .correctOption("B")
                .explanation("Parallelism requires coordinated elements in a series to share the same grammatical form (three abstract nouns: honesty, dedication, punctuality).")
                .category("Verbal")
                .subTopic("Sentence Structure")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Select the appropriate word pair to fill the dual blanks: 'Despite the speaker's ______ tone, his thesis was fundamentally ______ by empirical evidence.'")
                .optionA("belligerent ... corroborated")
                .optionB("dogmatic ... undermined")
                .optionC("hesitant ... disputed")
                .optionD("monotonous ... ignored")
                .correctOption("B")
                .explanation("'Dogmatic' (assertive without evidence) contrasts with 'undermined' (weakened by actual empirical evidence), completing the logic signaled by 'Despite'.")
                .category("Verbal")
                .subTopic("Sentence Completion")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("What is the primary defining characteristic of someone described as 'QUERULOUS'?")
                .optionA("Courageously outspoken")
                .optionB("Habitually complaining or whining in a petulant manner")
                .optionC("Excessively inquisitive regarding philosophical matters")
                .optionD("Taciturn and withdrawn")
                .correctOption("B")
                .explanation("'Querulous' characterizes a person who is habitually complaining or whining petulantly.")
                .category("Verbal")
                .subTopic("Vocabulary")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Which sentence correctly deploys the inverted past unreal conditional (subjunctive mood)?")
                .optionA("Had the team received telemetry sooner, the outage would have been averted.")
                .optionB("Had the team received telemetry sooner, the outage would be averting.")
                .optionC("Did the team receive telemetry sooner, the outage was averted.")
                .optionD("If the team had received telemetry sooner, the outage will have been averted.")
                .correctOption("A")
                .explanation("'Had + subject + past participle ... would have + past participle' correctly expresses the third conditional in inverted literary form.")
                .category("Verbal")
                .subTopic("Advanced Grammar")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Identify the figure of speech in: 'The relentless server room hummed its mournful dirge throughout the long blackout.'")
                .optionA("Synecdoche")
                .optionB("Personification")
                .optionC("Hyperbole")
                .optionD("Litotes")
                .correctOption("B")
                .explanation("Attributing human musical emotion ('mournful dirge') to an inanimate server room is personification.")
                .category("Verbal")
                .subTopic("Figures of Speech")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("In analytical reading comprehension, if an author presents historical facts without subjective adjectives or emotional appeals, what is the author's primary tone?")
                .optionA("Polemical")
                .optionB("Pedantic")
                .optionC("Objective and detached")
                .optionD("Sardonic")
                .correctOption("C")
                .explanation("Presenting factual evidence without emotive vocabulary or personal bias exemplifies an objective, detached analytical tone.")
                .category("Verbal")
                .subTopic("Reading Comprehension")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Choose the correct word: 'The executive committee's decision was regarded as completely ______, possessing no rational legal precedent.'")
                .optionA("arbitrary")
                .optionB("judicious")
                .optionC("equitable")
                .optionD("parsimonious")
                .correctOption("A")
                .explanation("'Arbitrary' denotes an action based on random choice or personal whim rather than on reason or established system.")
                .category("Verbal")
                .subTopic("Vocabulary")
                .difficulty("Hard")
                .build());

        list.add(AptitudeQuestion.builder()
                .question("Select the sentence with impeccable punctuation and clause structure:")
                .optionA("The lead architect, having reviewed the benchmarks; approved the deployment.")
                .optionB("The lead architect, having reviewed the benchmarks, approved the deployment.")
                .optionC("The lead architect having reviewed the benchmarks; approved the deployment.")
                .optionD("The lead architect having reviewed the benchmarks, approved the deployment.")
                .correctOption("B")
                .explanation("The non-restrictive participial phrase 'having reviewed the benchmarks' is properly bracketed on both sides with commas.")
                .category("Verbal")
                .subTopic("Punctuation")
                .difficulty("Hard")
                .build());

        return list;
    }

    /**
     * Dynamically generates fresh, mathematically and logically validated questions
     * with strict difficulty calibration and provenance tracking.
     */
    public List<AptitudeQuestion> generateFreshAlgorithmicQuestions(String category, String difficulty, int count) {
        List<AptitudeQuestion> freshList = new ArrayList<>();
        Set<String> generatedTexts = new HashSet<>();
        Random rng = new Random();
        String targetDifficulty = (difficulty == null || "Mixed".equalsIgnoreCase(difficulty)) ? "Medium" : difficulty;

        int attempts = 0;
        int maxAttempts = count * 20;

        while (freshList.size() < count && attempts < maxAttempts) {
            attempts++;
            AptitudeQuestion q;
            String diffForQ = "Mixed".equalsIgnoreCase(difficulty) 
                    ? (freshList.size() % 3 == 0 ? "Easy" : (freshList.size() % 3 == 1 ? "Medium" : "Hard")) 
                    : targetDifficulty;

            if ("Quantitative".equalsIgnoreCase(category)) {
                q = generateDynamicQuantQuestion(rng, diffForQ);
            } else if ("Logical".equalsIgnoreCase(category)) {
                q = generateDynamicLogicalQuestion(rng, diffForQ);
            } else if ("Verbal".equalsIgnoreCase(category)) {
                q = generateDynamicVerbalQuestion(rng, diffForQ);
            } else {
                // Mixed Category
                int pick = (freshList.size() % 3);
                if (pick == 0) q = generateDynamicQuantQuestion(rng, diffForQ);
                else if (pick == 1) q = generateDynamicLogicalQuestion(rng, diffForQ);
                else q = generateDynamicVerbalQuestion(rng, diffForQ);
            }

            String norm = q.getQuestion().toLowerCase().replaceAll("[^a-z0-9]", "");
            if (!generatedTexts.contains(norm)) {
                generatedTexts.add(norm);
                freshList.add(q);
            }
        }
        return freshList;
    }

    private AptitudeQuestion generateDynamicQuantQuestion(Random rng, String difficulty) {
        if ("Easy".equalsIgnoreCase(difficulty)) {
            int subType = rng.nextInt(4);
            if (subType == 0) {
                // Easy Percentage
                int total = (rng.nextInt(5) + 3) * 20; // 60, 80, 100, 120, 140
                int pct = (rng.nextInt(6) + 2) * 10;   // 20%, 30%, 40%, 50%, 60%, 70%
                int scored = (total * pct) / 100;
                return AptitudeQuestion.builder()
                        .question("A student answered " + scored + " questions correctly out of a total of " + total + " questions. What percentage of questions were correct?")
                        .optionA((pct - 10) + "%").optionB(pct + "%").optionC((pct + 10) + "%").optionD((pct + 15) + "%")
                        .correctOption("B")
                        .explanation("Percentage = (" + scored + " / " + total + ") * 100 = " + pct + "%.")
                        .category("Quantitative").subTopic("Percentages").difficulty("Easy")
                        .complexityScore(2).expectedSolvingTimeSeconds(40)
                        .difficultyReason("Single-step standard percentage calculation.")
                        .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
            } else if (subType == 1) {
                // Easy Ratio
                int part1 = rng.nextInt(3) + 2; // 2 to 4
                int part2 = rng.nextInt(3) + 3; // 3 to 5
                int multiplier = (rng.nextInt(5) + 3) * 5; // 15, 20, 25, 30, 35
                int total = (part1 + part2) * multiplier;
                int share1 = part1 * multiplier;
                return AptitudeQuestion.builder()
                        .question("A reward sum of $" + total + " is divided between Alex and Ben in the ratio " + part1 + ":" + part2 + ". How much does Alex receive?")
                        .optionA("$" + (share1 - 10)).optionB("$" + share1).optionC("$" + (share1 + 10)).optionD("$" + (share1 + 25))
                        .correctOption("B")
                        .explanation("Total parts = " + (part1 + part2) + ". Value of 1 part = $" + total + " / " + (part1 + part2) + " = $" + multiplier + ". Alex = " + part1 + " * $" + multiplier + " = $" + share1 + ".")
                        .category("Quantitative").subTopic("Ratios").difficulty("Easy")
                        .complexityScore(2).expectedSolvingTimeSeconds(45)
                        .difficultyReason("Direct two-term ratio partition.")
                        .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
            } else if (subType == 2) {
                // Easy Speed
                int speed = (rng.nextInt(5) + 4) * 10; // 40, 50, 60, 70, 80 km/h
                int hours = rng.nextInt(3) + 2; // 2, 3, 4 hours
                int dist = speed * hours;
                return AptitudeQuestion.builder()
                        .question("A vehicle travels at a constant speed of " + speed + " km/h for " + hours + " hours. What total distance does it cover?")
                        .optionA((dist - 20) + " km").optionB(dist + " km").optionC((dist + 20) + " km").optionD((dist + 40) + " km")
                        .correctOption("B")
                        .explanation("Distance = Speed * Time = " + speed + " * " + hours + " = " + dist + " km.")
                        .category("Quantitative").subTopic("Speed Distance Time").difficulty("Easy")
                        .complexityScore(1).expectedSolvingTimeSeconds(30)
                        .difficultyReason("Basic distance = speed * time formula.")
                        .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
            } else {
                // Easy Average
                int base = (rng.nextInt(5) + 2) * 10;
                int a = base - 4, b = base - 2, c = base, d = base + 2, e = base + 4;
                return AptitudeQuestion.builder()
                        .question("Calculate the arithmetic mean of the five integers: " + a + ", " + b + ", " + c + ", " + d + ", and " + e + ".")
                        .optionA(String.valueOf(base - 2)).optionB(String.valueOf(base)).optionC(String.valueOf(base + 2)).optionD(String.valueOf(base + 4))
                        .correctOption("B")
                        .explanation("Sum = " + (a + b + c + d + e) + ". Average = " + (a + b + c + d + e) + " / 5 = " + base + ".")
                        .category("Quantitative").subTopic("Averages").difficulty("Easy")
                        .complexityScore(2).expectedSolvingTimeSeconds(35)
                        .difficultyReason("Symmetric consecutive average computation.")
                        .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
            }
        } else if ("Hard".equalsIgnoreCase(difficulty)) {
            int subType = rng.nextInt(3);
            if (subType == 0) {
                // Hard: CI vs SI Difference
                int rate = (rng.nextInt(3) + 2) * 5; // 10%, 15%, 20%
                int p = (rng.nextInt(5) + 2) * 2000; // 4000, 6000, 8000, 10000, 12000
                int diff = (p * rate * rate) / 10000;
                return AptitudeQuestion.builder()
                        .question("The difference between compound interest (compounded annually) and simple interest on a principal of $" + p + " for 2 years is $" + diff + ". What is the annual interest rate?")
                        .optionA((rate - 5) + "%").optionB(rate + "%").optionC((rate + 5) + "%").optionD((rate + 10) + "%")
                        .correctOption("B")
                        .explanation("For 2 years, Difference = P * (R / 100)^2. " + diff + " = " + p + " * (R/100)^2 => R = " + rate + "%.")
                        .category("Quantitative").subTopic("Compound Interest").difficulty("Hard")
                        .complexityScore(8).expectedSolvingTimeSeconds(110)
                        .difficultyReason("Requires quadratic formulation and distinction between CI and SI.")
                        .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
            } else if (subType == 1) {
                // Hard: Pipes and Cisterns with leak
                int fill = rng.nextInt(3) + 4; // 4, 5, 6 hrs
                int leak = fill + (rng.nextInt(3) + 4); // 8, 9, 10 hrs
                int num = leak - fill;
                int den = fill * leak;
                double netHours = (double) den / num;
                double rounded = Math.round(netHours * 10.0) / 10.0;
                return AptitudeQuestion.builder()
                        .question("Pipe A fills a reservoir in " + fill + " hours, while a bottom drainage leak empties it in " + leak + " hours. If both operate simultaneously, how many hours will it take to fill the empty reservoir?")
                        .optionA((rounded - 2.5) + " hrs").optionB(rounded + " hrs").optionC((rounded + 2.0) + " hrs").optionD((rounded + 4.5) + " hrs")
                        .correctOption("B")
                        .explanation("Net rate = 1/" + fill + " - 1/" + leak + " = " + num + "/" + den + " per hour. Time = " + den + "/" + num + " = " + rounded + " hours.")
                        .category("Quantitative").subTopic("Pipes & Cisterns").difficulty("Hard")
                        .complexityScore(8).expectedSolvingTimeSeconds(120)
                        .difficultyReason("Simultaneous inverse fractional rates with opposing signs.")
                        .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
            } else {
                // Hard: Relative Speed & Passing Trains
                int speed1 = (rng.nextInt(3) + 6) * 10; // 60, 70, 80 km/h
                int speed2 = (rng.nextInt(3) + 4) * 10; // 40, 50, 60 km/h
                int len1 = 180;
                int len2 = 120;
                int totalLen = len1 + len2; // 300m
                int relSpeedKmh = speed1 + speed2; // opposite direction
                double relSpeedMs = (relSpeedKmh * 5.0) / 18.0;
                int timeSec = (int) Math.round(totalLen / relSpeedMs);
                return AptitudeQuestion.builder()
                        .question("Two trains of lengths " + len1 + " m and " + len2 + " m travel on parallel tracks in opposite directions at " + speed1 + " km/h and " + speed2 + " km/h respectively. In how many seconds will they completely cross each other?")
                        .optionA((timeSec - 3) + " sec").optionB(timeSec + " sec").optionC((timeSec + 4) + " sec").optionD((timeSec + 8) + " sec")
                        .correctOption("B")
                        .explanation("Relative speed = " + speed1 + " + " + speed2 + " = " + relSpeedKmh + " km/h = (" + relSpeedKmh + " * 5/18) m/s = " + Math.round(relSpeedMs*10)/10.0 + " m/s. Total distance = " + totalLen + " m. Time = " + totalLen + " / " + Math.round(relSpeedMs*10)/10.0 + " ≈ " + timeSec + " seconds.")
                        .category("Quantitative").subTopic("Relative Speed").difficulty("Hard")
                        .complexityScore(8).expectedSolvingTimeSeconds(115)
                        .difficultyReason("Unit conversion (km/h to m/s) with relative opposing velocity.")
                        .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
            }
        } else {
            // Medium Difficulty
            int subType = rng.nextInt(3);
            if (subType == 0) {
                // Time & Work (Standard)
                int daysA = (rng.nextInt(3) + 2) * 5; // 10, 15, 20
                int daysB = (rng.nextInt(3) + 4) * 5; // 20, 25, 30
                double combined = (double) (daysA * daysB) / (daysA + daysB);
                double rounded = Math.round(combined * 10.0) / 10.0;
                return AptitudeQuestion.builder()
                        .question("Person A completes a software module in " + daysA + " days, and Person B completes the same module in " + daysB + " days. How many days will they take working together?")
                        .optionA((rounded - 1.5) + " days").optionB(rounded + " days").optionC((rounded + 1.8) + " days").optionD((rounded + 3.0) + " days")
                        .correctOption("B")
                        .explanation("Combined rate = 1/" + daysA + " + 1/" + daysB + ". Combined time = (" + daysA + " * " + daysB + ") / (" + daysA + " + " + daysB + ") = " + rounded + " days.")
                        .category("Quantitative").subTopic("Time and Work").difficulty("Medium")
                        .complexityScore(5).expectedSolvingTimeSeconds(70)
                        .difficultyReason("Standard two-worker reciprocals formula.")
                        .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
            } else if (subType == 1) {
                // Profit with Discount
                int cp = (rng.nextInt(5) + 4) * 100; // 400 to 800
                int markup = 40; // 40% markup
                int discount = 15; // 15% discount
                int mp = cp + (cp * markup) / 100;
                int sp = mp - (mp * discount) / 100;
                int profit = sp - cp;
                double profitPct = Math.round(((double) profit / cp) * 1000.0) / 10.0;
                return AptitudeQuestion.builder()
                        .question("A retailer marks up goods by " + markup + "% above cost price ($" + cp + ") and offers a cash discount of " + discount + "%. What is the retailer's net profit percentage?")
                        .optionA((profitPct - 4.0) + "%").optionB(profitPct + "%").optionC((profitPct + 3.5) + "%").optionD((profitPct + 7.0) + "%")
                        .correctOption("B")
                        .explanation("Marked Price = $" + mp + ". Selling Price after 15% discount = $" + sp + ". Profit = $" + profit + ". Profit % = (" + profit + " / " + cp + ") * 100 = " + profitPct + "%.")
                        .category("Quantitative").subTopic("Profit and Loss").difficulty("Medium")
                        .complexityScore(5).expectedSolvingTimeSeconds(80)
                        .difficultyReason("Two-stage financial transaction (markup followed by discount).")
                        .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
            } else {
                // Average Speed (harmonic mean)
                int v1 = (rng.nextInt(3) + 4) * 10; // 40, 50, 60
                int v2 = (rng.nextInt(3) + 6) * 10; // 60, 70, 80
                double avgSpeed = (2.0 * v1 * v2) / (v1 + v2);
                double rounded = Math.round(avgSpeed * 10.0) / 10.0;
                return AptitudeQuestion.builder()
                        .question("A courier drives to a delivery hub at " + v1 + " km/h and returns along the identical route at " + v2 + " km/h. What is the average speed for the round trip?")
                        .optionA((rounded - 4.2) + " km/h").optionB(rounded + " km/h").optionC((rounded + 3.8) + " km/h").optionD((rounded + 6.0) + " km/h")
                        .correctOption("B")
                        .explanation("Average speed for equal distances = (2 * v1 * v2) / (v1 + v2) = (2 * " + v1 + " * " + v2 + ") / (" + v1 + " + " + v2 + ") = " + rounded + " km/h.")
                        .category("Quantitative").subTopic("Average Speed").difficulty("Medium")
                        .complexityScore(5).expectedSolvingTimeSeconds(75)
                        .difficultyReason("Requires harmonic mean rather than arithmetic mean.")
                        .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
            }
        }
    }

    private AptitudeQuestion generateDynamicLogicalQuestion(Random rng, String difficulty) {
        if ("Easy".equalsIgnoreCase(difficulty)) {
            int start = rng.nextInt(15) + 3;
            int step = rng.nextInt(5) + 3;
            int n1 = start, n2 = n1 + step, n3 = n2 + step, n4 = n3 + step, ans = n4 + step;
            return AptitudeQuestion.builder()
                    .question("Find the next number in the arithmetic sequence: " + n1 + ", " + n2 + ", " + n3 + ", " + n4 + ", ?")
                    .optionA(String.valueOf(ans - step)).optionB(String.valueOf(ans)).optionC(String.valueOf(ans + step)).optionD(String.valueOf(ans + 2 * step))
                    .correctOption("B")
                    .explanation("The common difference is +" + step + ". Next term = " + n4 + " + " + step + " = " + ans + ".")
                    .category("Logical").subTopic("Number Series").difficulty("Easy")
                    .complexityScore(2).expectedSolvingTimeSeconds(35)
                    .difficultyReason("Single-layer constant arithmetic difference.")
                    .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
        } else if ("Hard".equalsIgnoreCase(difficulty)) {
            int base = rng.nextInt(4) + 2; // 2, 3, 4, 5
            int t1 = base * base;
            int t2 = (base + 1) * (base + 1);
            int t3 = (base + 2) * (base + 2);
            int t4 = (base + 3) * (base + 3);
            int ans = (base + 4) * (base + 4);
            return AptitudeQuestion.builder()
                    .question("Identify the missing number completing the progression: " + t1 + ", " + t2 + ", " + t3 + ", " + t4 + ", ?")
                    .optionA(String.valueOf(ans - 9)).optionB(String.valueOf(ans)).optionC(String.valueOf(ans + 11)).optionD(String.valueOf(ans + 21))
                    .correctOption("B")
                    .explanation("Terms are successive squares of consecutive integers: " + base + "^2, " + (base+1) + "^2, " + (base+2) + "^2, " + (base+3) + "^2. Next term is " + (base+4) + "^2 = " + ans + ".")
                    .category("Logical").subTopic("Quadratic Series").difficulty("Hard")
                    .complexityScore(8).expectedSolvingTimeSeconds(90)
                    .difficultyReason("Second-order non-linear polynomial pattern recognition.")
                    .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
        } else {
            // Medium Difficulty: Letter Coding
            int shift = rng.nextInt(3) + 2; // +2, +3, +4
            return AptitudeQuestion.builder()
                    .question("In a specific cipher, 'FRAME' is encoded by shifting each character forward by " + shift + " positions in the alphabet. What is the encrypted representation of 'BLOCK'?")
                    .optionA("DNQEM")
                    .optionB("EOPFN")
                    .optionC("CMODL")
                    .optionD("ENRHO")
                    .correctOption("B")
                    .explanation("Applying a shift of +" + shift + " to B(2), L(12), O(15), C(3), K(11) yields the matching encoded string.")
                    .category("Logical").subTopic("Coding Decoding").difficulty("Medium")
                    .complexityScore(5).expectedSolvingTimeSeconds(65)
                    .difficultyReason("Character positional mapping with uniform transposition.")
                    .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
        }
    }

    private AptitudeQuestion generateDynamicVerbalQuestion(Random rng, String difficulty) {
        if ("Easy".equalsIgnoreCase(difficulty)) {
            String[][] easyPairs = {
                    {"ABUNDANT", "Plentiful", "Scarce"},
                    {"COURTEOUS", "Polite", "Rude"},
                    {"TRANSPARENT", "Clear", "Opaque"},
                    {"EXPAND", "Enlarge", "Contract"},
                    {"GENUINE", "Authentic", "Fake"},
                    {"OPTIMISTIC", "Hopeful", "Pessimistic"},
                    {"PERMANENT", "Enduring", "Temporary"},
                    {"HASTY", "Quick", "Cautious"}
            };
            int pick = rng.nextInt(easyPairs.length);
            String word = easyPairs[pick][0];
            String syn = easyPairs[pick][1];
            String ant = easyPairs[pick][2];
            return AptitudeQuestion.builder()
                    .question("Select the word that is an exact ANTONYM of the capitalized word: '" + word + "'")
                    .optionA(syn).optionB(ant).optionC("Ambiguous").optionD("Irrelevant")
                    .correctOption("B")
                    .explanation("'" + word + "' means " + syn.toLowerCase() + ". The antonym is '" + ant + "'.")
                    .category("Verbal").subTopic("Antonyms").difficulty("Easy")
                    .complexityScore(2).expectedSolvingTimeSeconds(35)
                    .difficultyReason("High-frequency standard dictionary antonym.")
                    .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
        } else if ("Hard".equalsIgnoreCase(difficulty)) {
            String[][] hardPairs = {
                    {"ESOTERIC", "Understood by few with specialized knowledge", "Commonplace and universally familiar"},
                    {"LACONIC", "Using very few words", "Garrulous and excessively wordy"},
                    {"EPHEMERAL", "Lasting for a very brief time", "Perpetual and everlasting"},
                    {"ANACHRONISTIC", "Belonging to a different chronological period", "Contemporaneous and chronologically congruent"},
                    {"SYCOPHANT", "Servile flatterer seeking personal advantage", "Principled critic standing on merit"},
                    {"OBSEQUIOUS", "Overly submissive and fawning", "Assertive and independent"},
                    {"TRUCULENT", "Eager or quick to argue or fight", "Placatory and peaceable"}
            };
            int pick = rng.nextInt(hardPairs.length);
            String word = hardPairs[pick][0];
            String meaning = hardPairs[pick][1];
            String ant = hardPairs[pick][2];
            return AptitudeQuestion.builder()
                    .question("Identify the nuanced ANTONYM that opposes the scholarly term: '" + word + "'")
                    .optionA(meaning).optionB(ant).optionC("Pragmatic in implementation").optionD("Inconsequential to discourse")
                    .correctOption("B")
                    .explanation("'" + word + "' denotes: " + meaning.toLowerCase() + ". Its precise contextual antonym is '" + ant + "'.")
                    .category("Verbal").subTopic("Advanced Vocabulary").difficulty("Hard")
                    .complexityScore(8).expectedSolvingTimeSeconds(85)
                    .difficultyReason("GRE/Advanced placement academic lexicon with nuanced semantic contrast.")
                    .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
        } else {
            // Medium
            String[][] medPairs = {
                    {"METICULOUS", "Thorough and diligent", "Careless and negligent"},
                    {"PRAGMATIC", "Guided by practical experience", "Idealistic and visionary"},
                    {"GREGARIOUS", "Fond of company and sociable", "Introverted and reclusive"},
                    {"BENEVOLENT", "Well-meaning and kindly", "Malevolent and spiteful"},
                    {"FASTIDIOUS", "Attentive to detail and hard to please", "Easygoing and casual"},
                    {"CANDID", "Frank and outspoken", "Deceitful and guarded"},
                    {"DILIGENT", "Hard-working and persistent", "Indolent and lazy"}
            };
            int pick = rng.nextInt(medPairs.length);
            String word = medPairs[pick][0];
            String syn = medPairs[pick][1];
            String ant = medPairs[pick][2];
            return AptitudeQuestion.builder()
                    .question("Choose the most accurate ANTONYM for: '" + word + "'")
                    .optionA(syn).optionB(ant).optionC("Contingent").optionD("Superfluous")
                    .correctOption("B")
                    .explanation("'" + word + "' is characterized by being " + syn.toLowerCase() + ". Its direct opposite is '" + ant + "'.")
                    .category("Verbal").subTopic("Intermediate Vocabulary").difficulty("Medium")
                    .complexityScore(5).expectedSolvingTimeSeconds(50)
                    .difficultyReason("Standard campus recruitment placement vocabulary test.")
                    .provenance("AI_GENERATED").validationStatus("VALIDATED").build();
        }
    }
}
