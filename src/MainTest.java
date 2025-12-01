public class MainTest {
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

        System.out.println("\nGenerating Report to Console:");
        list.generateReport();

        System.out.println("\nSorting by Score...");
        list.sortByScore();
        list.generateReport();

        System.out.println("\nGenerating Report to File...");
        list.generateReportToFile("HackathonReport_Test.txt");

        // Test findTeamByID
        System.out.println("\n--- Team ID Lookup Test ---");
        AbstractTeam team100 = list.findTeamByID("100");
        if (team100 != null) {
            System.out.println("Found: " + team100.getShortDetails());
        }

        AbstractTeam team999 = list.findTeamByID("999");
        if (team999 == null) {
            System.out.println("Team 999 not found (expected).");
        }

        System.out.println("\nTests Completed.");
    }
}
