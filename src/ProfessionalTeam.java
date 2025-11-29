import java.util.Arrays;

public class ProfessionalTeam extends AbstractTeam {

    public ProfessionalTeam(String teamID, String teamName, String university, String category, int[] scores) {
        super(teamID, teamName, university, category, scores);
    }

    @Override
    public double getOverallScore() {
        if (scores == null || scores.length == 0)
            return 0.0;
        if (scores.length == 1)
            return scores[0];

        int[] sortedScores = Arrays.copyOf(scores, scores.length);
        Arrays.sort(sortedScores);

        // Remove lowest (index 0)
        // Apply weights to the rest.
        // Assumption: Weights increase linearly with the rank of the score (1, 2, 3...)

        double weightedSum = 0;
        double totalWeight = 0;

        // Start from index 1 (second lowest) to length-1 (highest)
        // Weight starts at 1
        for (int i = 1; i < sortedScores.length; i++) {
            int weight = i; // 1, 2, 3...
            weightedSum += sortedScores[i] * weight;
            totalWeight += weight;
        }

        return weightedSum / totalWeight;
    }
}
