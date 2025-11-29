public class Main {
    public static void main(String[] args) {
        System.out.println("Running Console Tests...");

        // Stage 4: Class Testing
        System.out.println("\n--- Stage 4: Class Testing ---");
        int[] scores1 = { 3, 1, 1, 5 };
        StudentTeam st = new StudentTeam("100", "Code Innovators", "UM", "Web Development", scores1);
        System.out.println("Student Team Created:");
        System.out.println(st.getFullDetails());
        System.out.println("Calculated Score (Trimmed Mean): " + st.getOverallScore());

        int[] scores2 = { 1, 3, 3, 3 };
        ProfessionalTeam pt = new ProfessionalTeam("101", "Cyber Titans", "UTM", "Cybersecurity", scores2);
        System.out.println("\nProfessional Team Created:");
        System.out.println(pt.getFullDetails());
        System.out.println("Calculated Score (Weighted Avg): " + pt.getOverallScore());

        // Stage 5: File I/O and Report Testing
        System.out.println("\n--- Stage 5: File I/O and Report Testing ---");
        TeamList list = new TeamList();
        System.out.println("Loading data from HackathonTeams.csv...");
        list.loadData("HackathonTeams.csv");

        System.out.println("Generating Report to Console:");
        list.generateReport();

        System.out.println("Sorting by Score...");
        list.sortByScore();
        list.generateReport();

        System.out.println("Generating Report to File...");
        list.generateReportToFile("HackathonReport_Test.txt");

        // Team ID Lookup
        System.out.println("\n--- Team ID Lookup ---");
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        while (true) {
            System.out.print("Enter team ID (or 'exit' to quit): ");
            String id = scanner.nextLine().trim();
            if (id.equalsIgnoreCase("exit")) {
                break;
            }
            AbstractTeam team = list.findTeamByID(id);
            if (team != null) {
                System.out.println(team.getShortDetails());
            } else {
                System.out.println("Team not found.");
            }
        }
        scanner.close();

        System.out.println("Tests Completed.");
    }
}