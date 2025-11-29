import java.util.Arrays;

public abstract class AbstractTeam {
    protected String teamID;
    protected String teamName;
    protected String university;
    protected String category;
    protected int[] scores;

    public AbstractTeam(String teamID, String teamName, String university, String category, int[] scores) {
        this.teamID = teamID;
        this.teamName = teamName;
        this.university = university;
        this.category = category;
        this.scores = scores;
    }

    public abstract double getOverallScore();

    public String getFullDetails() {
        return "Team ID: " + teamID +
                "\nName: " + teamName +
                "\nUniversity: " + university +
                "\nCategory: " + category +
                "\nScores: " + Arrays.toString(scores) +
                "\nOverall Score: " + String.format("%.2f", getOverallScore());
    }

    public String getShortDetails() {
        return "TID " + teamID + " (" + teamName + ") has an overall score of " + String.format("%.2f", getOverallScore());
    }

    public String getTeamID() {
        return teamID;
    }

    public String getTeamName() {
        return teamName;
    }

    public String getUniversity() {
        return university;
    }

    public String getCategory() {
        return category;
    }

    public int[] getScores() {
        return scores;
    }
    
    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }
    
    public void setUniversity(String university) {
        this.university = university;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public void setScores(int[] scores) {
        this.scores = scores;
    }
}
