import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainFrame extends JFrame {
    private TeamList teamList;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextArea statusBar;

    public MainFrame(TeamList teamList) {
        this.teamList = teamList;
        initializeUI();
        refreshTable();
    }

    private void initializeUI() {
        setTitle("Hackathon Team Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Table
        String[] columnNames = { "ID", "Name", "University", "Category", "Type", "Overall Score" };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showTeamDetails();
                }
            }
        });
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel();
        JButton btnAdd = new JButton("Add Team");
        JButton btnEdit = new JButton("Edit Team");
        JButton btnRemove = new JButton("Remove Team");
        JButton btnSort = new JButton("Sort by Score");
        JButton btnDetails = new JButton("View Details");
        JButton btnRefresh = new JButton("Refresh"); // Reloads/Refreshes view
        JButton btnClose = new JButton("Save & Exit");

        // Filter ComboBox
        JLabel filterLabel = new JLabel("Filter by Type:");
        String[] filterOptions = { "All Teams", "Student Teams", "Professional Teams" };
        JComboBox<String> filterCombo = new JComboBox<>(filterOptions);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnRemove);
        buttonPanel.add(btnSort);
        buttonPanel.add(btnDetails);
        buttonPanel.add(new JSeparator(SwingConstants.VERTICAL));
        buttonPanel.add(filterLabel);
        buttonPanel.add(filterCombo);
        buttonPanel.add(new JSeparator(SwingConstants.VERTICAL));
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnClose);

        add(buttonPanel, BorderLayout.NORTH);

        // Status Bar
        statusBar = new JTextArea(2, 50);
        statusBar.setEditable(false);
        add(new JScrollPane(statusBar), BorderLayout.SOUTH);

        // Action Listeners
        btnAdd.addActionListener(e -> showAddTeamDialog());
        btnEdit.addActionListener(e -> showEditTeamDialog());
        btnRemove.addActionListener(e -> removeTeam());
        btnSort.addActionListener(e -> {
            teamList.sortByScore();
            refreshTable();
            statusBar.setText("Teams sorted by overall score.");
        });
        btnDetails.addActionListener(e -> showTeamDetails());
        btnRefresh.addActionListener(e -> refreshTable());
        btnClose.addActionListener(e -> {
            teamList.saveData("HackathonTeams.csv");
            teamList.generateReportToFile("HackathonReport.txt");
            System.exit(0);
        });
        filterCombo.addActionListener(e -> {
            String selected = (String) filterCombo.getSelectedItem();
            applyFilter(selected);
        });
    }

    private void applyFilter(String filterType) {
        tableModel.setRowCount(0);
        int count = 0;

        for (AbstractTeam team : teamList.getTeams()) {
            boolean shouldShow = false;

            switch (filterType) {
                case "All Teams":
                    shouldShow = true;
                    break;
                case "Student Teams":
                    shouldShow = (team instanceof StudentTeam);
                    break;
                case "Professional Teams":
                    shouldShow = (team instanceof ProfessionalTeam);
                    break;
            }

            if (shouldShow) {
                String type = (team instanceof StudentTeam) ? "Student" : "Professional";
                Object[] row = {
                        team.getTeamID(),
                        team.getTeamName(),
                        team.getUniversity(),
                        team.getCategory(),
                        type,
                        String.format("%.2f", team.getOverallScore())
                };
                tableModel.addRow(row);
                count++;
            }
        }

        statusBar.setText("Filter applied: " + filterType + " (" + count + " teams shown)");
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (AbstractTeam team : teamList.getTeams()) {
            String type = (team instanceof StudentTeam) ? "Student" : "Professional";
            Object[] row = {
                    team.getTeamID(),
                    team.getTeamName(),
                    team.getUniversity(),
                    team.getCategory(),
                    type,
                    String.format("%.2f", team.getOverallScore())
            };
            tableModel.addRow(row);
        }
        statusBar.setText("Table refreshed. Total teams: " + teamList.getTeams().size());
    }

    private void showAddTeamDialog() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField uniField = new JTextField();
        JTextField catField = new JTextField();
        JTextField scoresField = new JTextField(); // Comma separated

        Object[] message = {
                "Team ID:", idField,
                "Team Name:", nameField,
                "University:", uniField,
                "Category:", catField,
                "Scores (comma separated, 0-5, e.g. 5,4,3,2):", scoresField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add New Team", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String uni = uniField.getText().trim();
                String cat = catField.getText().trim();
                String scoresText = scoresField.getText().trim();

                String[] scoreParts = scoresText.split(",");
                int[] scores = new int[scoreParts.length];
                for (int i = 0; i < scoreParts.length; i++) {
                    int s = Integer.parseInt(scoreParts[i].trim());
                    if (s < 0 || s > 5)
                        throw new NumberFormatException("Score out of range");
                    scores[i] = s;
                }

                AbstractTeam newTeam;
                int idNum = Integer.parseInt(id);
                if (idNum % 2 == 0) {
                    newTeam = new StudentTeam(id, name, uni, cat, scores);
                } else {
                    newTeam = new ProfessionalTeam(id, name, uni, cat, scores);
                }

                teamList.addTeam(newTeam);
                refreshTable();
                statusBar.setText("Team added successfully.");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid input! Please check ID and Scores.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditTeamDialog() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a team to edit.", "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        AbstractTeam team = teamList.getTeam(selectedRow); // Assuming table order matches list order if not sorted.
        // Wait, if sorted, indices won't match.
        // Better to find team by ID or use the object from the list if the list is
        // sorted.
        // Since teamList.sortByScore() sorts the actual list, the indices should match
        // the table if I refresh immediately.
        // Yes, refreshTable iterates over teamList. So indices match.

        JTextField nameField = new JTextField(team.getTeamName());
        JTextField uniField = new JTextField(team.getUniversity());
        JTextField catField = new JTextField(team.getCategory());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < team.getScores().length; i++) {
            sb.append(team.getScores()[i]);
            if (i < team.getScores().length - 1)
                sb.append(",");
        }
        JTextField scoresField = new JTextField(sb.toString());

        Object[] message = {
                "Team Name:", nameField,
                "University:", uniField,
                "Category:", catField,
                "Scores (comma separated):", scoresField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Edit Team", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                team.setTeamName(nameField.getText().trim());
                team.setUniversity(uniField.getText().trim());
                team.setCategory(catField.getText().trim());

                String scoresText = scoresField.getText().trim();
                String[] scoreParts = scoresText.split(",");
                int[] scores = new int[scoreParts.length];
                for (int i = 0; i < scoreParts.length; i++) {
                    int s = Integer.parseInt(scoreParts[i].trim());
                    if (s < 0 || s > 5)
                        throw new NumberFormatException("Score out of range");
                    scores[i] = s;
                }
                team.setScores(scores);

                refreshTable();
                statusBar.setText("Team updated successfully.");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid input! Please check Scores.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void removeTeam() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a team to remove.", "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to remove this team?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            teamList.removeTeam(selectedRow);
            refreshTable();
            statusBar.setText("Team removed.");
        }
    }

    private void showTeamDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a team to view details.", "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        AbstractTeam team = teamList.getTeam(selectedRow);
        JOptionPane.showMessageDialog(this, team.getFullDetails(), "Team Details", JOptionPane.INFORMATION_MESSAGE);
    }
}
