public class TestReport {
    public static void main(String[] args) {
        TeamList list = new TeamList();
        list.loadData("HackathonTeams.csv");
        list.sortByScore();
        list.generateReportToFile("NewReport.txt");
        System.out.println("New report generated!");
    }
}
