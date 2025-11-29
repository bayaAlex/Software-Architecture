import javax.swing.*;

public class MainGUI {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TeamList teamList = new TeamList();
            teamList.loadData("HackathonTeams.csv");

            MainFrame frame = new MainFrame(teamList);
            frame.setVisible(true);
        });
    }
}
