import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class TeamList {
    private ArrayList<AbstractTeam> teams;

    public TeamList() {
        this.teams = new ArrayList<>();
    }

    public void addTeam(AbstractTeam team) {
        teams.add(team);
    }

    public void removeTeam(AbstractTeam team) {
        teams.remove(team);
    }

    public void removeTeam(int index) {
        if (index >= 0 && index < teams.size()) {
            teams.remove(index);
        }
    }

    public AbstractTeam getTeam(int index) {
        if (index >= 0 && index < teams.size()) {
            return teams.get(index);
        }
        return null;
    }

    public ArrayList<AbstractTeam> getTeams() {
        return teams;
    }

    public AbstractTeam findTeamByID(String teamID) {
        for (AbstractTeam team : teams) {
            if (team.getTeamID().equals(teamID)) {
                return team;
            }
        }
        return null;
    }

    public void loadData(String filename) {
        teams.clear();
        java.util.HashSet<String> teamIDs = new java.util.HashSet<>();
        int lineNumber = 0;
        int validTeams = 0;
        int errorCount = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty())
                    continue;

                if (firstLine && line.toLowerCase().startsWith("teamid")) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;

                String[] parts = line.split(",");

                // Validation 1: Check minimum columns
                if (parts.length < 8) {
                    System.err.println(
                            "Line " + lineNumber + ": Invalid format - expected 8 columns, found " + parts.length);
                    errorCount++;
                    continue;
                }

                String teamID = parts[0].trim();
                String teamName = parts[1].trim();
                String university = parts[2].trim();
                String category = parts[3].trim();

                // Validation 2: Check for empty required fields
                if (teamID.isEmpty() || teamName.isEmpty() || university.isEmpty() || category.isEmpty()) {
                    System.err.println("Line " + lineNumber + ": Empty required field(s)");
                    errorCount++;
                    continue;
                }

                // Validation 3: Check for duplicate team IDs
                if (teamIDs.contains(teamID)) {
                    System.err.println("Line " + lineNumber + ": Duplicate Team ID: " + teamID);
                    errorCount++;
                    continue;
                }

                // Parse and validate scores
                int[] scores = new int[4];
                boolean scoreError = false;

                for (int i = 0; i < 4; i++) {
                    try {
                        scores[i] = Integer.parseInt(parts[4 + i].trim());

                        // Validation 4: Check score range (0-5)
                        if (scores[i] < 0 || scores[i] > 5) {
                            System.err.println("Line " + lineNumber + ": Score out of range (0-5): " + scores[i]);
                            scoreError = true;
                            errorCount++;
                            break;
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Line " + lineNumber + ": Invalid score format at position " + (i + 1));
                        scoreError = true;
                        errorCount++;
                        break;
                    }
                }

                if (scoreError) {
                    continue;
                }

                // All validations passed, create team
                AbstractTeam team;
                try {
                    int idNum = Integer.parseInt(teamID);
                    if (idNum % 2 == 0) {
                        team = new StudentTeam(teamID, teamName, university, category, scores);
                    } else {
                        team = new ProfessionalTeam(teamID, teamName, university, category, scores);
                    }
                } catch (NumberFormatException e) {
                    // If ID is not a number, default to StudentTeam
                    team = new StudentTeam(teamID, teamName, university, category, scores);
                }

                teams.add(team);
                teamIDs.add(teamID);
                validTeams++;
            }

            System.out.println("Data loaded: " + validTeams + " valid teams, " + errorCount + " errors found.");
        } catch (IOException e) {
            System.err.println("Error loading data: " + e.getMessage());
        }
    }

    public void saveData(String filename) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            bw.write("TeamID,TeamName,University,Category,Score1,Score2,Score3,Score4");
            bw.newLine();
            for (AbstractTeam team : teams) {
                StringBuilder sb = new StringBuilder();
                sb.append(team.getTeamID()).append(",")
                        .append(team.getTeamName()).append(",")
                        .append(team.getUniversity()).append(",")
                        .append(team.getCategory());

                for (int score : team.getScores()) {
                    sb.append(",").append(score);
                }
                bw.write(sb.toString());
                bw.newLine();
            }
            System.out.println("Data saved successfully.");
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    public void sortByScore() {
        Collections.sort(teams, new Comparator<AbstractTeam>() {
            @Override
            public int compare(AbstractTeam t1, AbstractTeam t2) {
                return Double.compare(t2.getOverallScore(), t1.getOverallScore()); // Descending
            }
        });
    }

    public AbstractTeam findTopTeam() {
        if (teams.isEmpty())
            return null;
        AbstractTeam top = teams.get(0);
        for (AbstractTeam t : teams) {
            if (t.getOverallScore() > top.getOverallScore()) {
                top = t;
            }
        }
        return top;
    }

    public double calculateAverageScore() {
        if (teams.isEmpty())
            return 0.0;
        double sum = 0;
        for (AbstractTeam t : teams) {
            sum += t.getOverallScore();
        }
        return sum / teams.size();
    }

    public double findMaxScore() {
        AbstractTeam top = findTopTeam();
        return top != null ? top.getOverallScore() : 0.0;
    }

    public double findMinScore() {
        if (teams.isEmpty())
            return 0.0;
        double min = teams.get(0).getOverallScore();
        for (AbstractTeam t : teams) {
            if (t.getOverallScore() < min) {
                min = t.getOverallScore();
            }
        }
        return min;
    }

    public String getScoreFrequency() {
        int[] frequency = new int[6]; // Scores 0-5

        for (AbstractTeam team : teams) {
            for (int score : team.getScores()) {
                if (score >= 0 && score <= 5) {
                    frequency[score]++;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Score Frequency Distribution:\n");
        for (int i = 0; i <= 5; i++) {
            sb.append(String.format("Score %d: %d times\n", i, frequency[i]));
        }
        return sb.toString();
    }

    public void generateReport() {
        System.out.println("---------- Hackathon Report ----------");
        System.out.println("Total Teams: " + teams.size());
        System.out.printf("Average Score: %.2f%n", calculateAverageScore());
        System.out.printf("Max Score: %.2f%n", findMaxScore());
        System.out.printf("Min Score: %.2f%n", findMinScore());
        System.out.println("--------------------------------------");
        for (AbstractTeam t : teams) {
            System.out.println(t.getShortDetails());
        }
        System.out.println("--------------------------------------");
        System.out.println(getScoreFrequency());
        System.out.println("--------------------------------------");
    }

    public void generateReportToFile(String filename) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            bw.write("========================================");
            bw.newLine();
            bw.write("       HACKATHON COMPETITION REPORT    ");
            bw.newLine();
            bw.write("========================================");
            bw.newLine();
            bw.newLine();

            // Summary Statistics
            bw.write("SUMMARY STATISTICS:");
            bw.newLine();
            bw.write("  Total Teams: " + teams.size());
            bw.newLine();
            bw.write(String.format("  Average Score: %.2f", calculateAverageScore()));
            bw.newLine();
            bw.write(String.format("  Highest Score: %.2f", findMaxScore()));
            bw.newLine();
            bw.write(String.format("  Lowest Score: %.2f", findMinScore()));
            bw.newLine();
            bw.newLine();

            // Top Scorer Details
            bw.write("========================================");
            bw.newLine();
            bw.write("TOP SCORER - TEAM WITH HIGHEST SCORE:");
            bw.newLine();
            bw.write("========================================");
            bw.newLine();
            AbstractTeam topTeam = findTopTeam();
            if (topTeam != null) {
                bw.write(topTeam.getFullDetails());
                bw.newLine();
            } else {
                bw.write("No teams found.");
                bw.newLine();
            }
            bw.newLine();

            // All Teams Table
            bw.write("========================================");
            bw.newLine();
            bw.write("ALL TEAMS (Sorted by Score):");
            bw.newLine();
            bw.write("========================================");
            bw.newLine();
            for (AbstractTeam t : teams) {
                bw.write(t.getShortDetails());
                bw.newLine();
            }
            bw.newLine();

            // Score Frequency Report
            bw.write("========================================");
            bw.newLine();
            bw.write("SCORE FREQUENCY ANALYSIS:");
            bw.newLine();
            bw.write("========================================");
            bw.newLine();
            bw.write(getScoreFrequency());
            bw.write("========================================");
            bw.newLine();

            System.out.println("Report generated to " + filename);
        } catch (IOException e) {
            System.err.println("Error generating report: " + e.getMessage());
        }
    }
}
