import java.util.Arrays;

public class StudentTeam extends AbstractTeam {

    public StudentTeam(String teamID, String teamName, String university, String category, int[] scores) {
        super(teamID, teamName, university, category, scores);
    }

    @Override
    public double getOverallScore() {
        if (scores == null || scores.length < 3) {
            // Fallback if not enough scores to trim
            if (scores == null || scores.length == 0) return 0.0;
            double sum = 0;
            for (int s : scores) sum += s;
            return sum / scores.length;
        }

        int[] sortedScores = Arrays.copyOf(scores, scores.length);
        Arrays.sort(sortedScores);

        // Remove lowest (index 0) and highest (index length-1)
        double sum = 0;
        for (int i = 1; i < sortedScores.length - 1; i++) {
            sum += sortedScores[i];
        }

        return sum / (sortedScores.length - 2);
    }
}
