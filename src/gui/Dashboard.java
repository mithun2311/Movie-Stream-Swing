package gui;

import database.DBConnection;

import javax.swing.*;
import java.awt.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class Dashboard extends JFrame {

    JPanel moviesPanel;

    JButton historyButton;
    JButton logoutButton;

    String loggedInUser;

    public Dashboard(String username) {

        loggedInUser = username;

        setTitle("Movie Dashboard");

        setSize(1000, 700);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // Top Panel
        JPanel topPanel = new JPanel();

        historyButton =
                new JButton("Watch History");

        logoutButton =
                new JButton("Logout");

        topPanel.add(historyButton);

        topPanel.add(logoutButton);

        add(topPanel, BorderLayout.NORTH);

        // Movies Panel
        moviesPanel = new JPanel();

        moviesPanel.setLayout(
                new GridLayout(0, 3, 20, 20)
        );

        moviesPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JScrollPane scrollPane =
                new JScrollPane(moviesPanel);

        add(scrollPane, BorderLayout.CENTER);

        // Open User-Specific Watch History
        historyButton.addActionListener(e -> {

            new WatchHistoryFrame(loggedInUser);
        });

        // Logout Logic
        logoutButton.addActionListener(e -> {

            dispose();

            new LoginFrame();
        });

        loadMovies();

        setVisible(true);
    }

    public void loadMovies() {

        try {

            Connection con =
                    DBConnection.getConnection();

            Statement stmt =
                    con.createStatement();

            ResultSet rs =
                    stmt.executeQuery("SELECT * FROM movies");

            while (rs.next()) {

                String title =
                        rs.getString("title");

                String genre =
                        rs.getString("genre");

                double rating =
                        rs.getDouble("rating");

                int year =
                        rs.getInt("year");

                String imagePath =
                        rs.getString("image");

                JPanel card = new JPanel();

                card.setLayout(
                        new BoxLayout(card, BoxLayout.Y_AXIS)
                );

                card.setBorder(
                        BorderFactory.createLineBorder(Color.GRAY)
                );

                // Movie Poster
                ImageIcon icon =
                        new ImageIcon(imagePath);

                Image image =
                        icon.getImage().getScaledInstance(
                                200,
                                250,
                                Image.SCALE_SMOOTH
                        );

                JLabel imageLabel =
                        new JLabel(new ImageIcon(image));

                // Movie Details
                JLabel titleLabel =
                        new JLabel(title);

                JLabel genreLabel =
                        new JLabel("Genre: " + genre);

                JLabel ratingLabel =
                        new JLabel("Rating: " + rating);

                JLabel yearLabel =
                        new JLabel("Year: " + year);

                JButton watchButton =
                        new JButton("Watch");

                // Watch Button Logic
                watchButton.addActionListener(e -> {

    try {

        Connection historyCon =
                DBConnection.getConnection();

        String watchedTime =
                java.time.LocalDateTime.now()
                .format(
                        java.time.format.DateTimeFormatter
                                .ofPattern("dd-MM-yyyy HH:mm:ss")
                );

        // Check if movie already exists for user
        String checkQuery =
                "SELECT * FROM history WHERE username=? AND title=?";

        PreparedStatement checkPs =
                historyCon.prepareStatement(checkQuery);

        checkPs.setString(1, loggedInUser);

        checkPs.setString(2, title);

        ResultSet crs =
                checkPs.executeQuery();

        // If movie already watched -> UPDATE time
        if (crs.next()) {

            String updateQuery =
                    "UPDATE history SET watched_time=? " +
                    "WHERE username=? AND title=?";

            PreparedStatement updatePs =
                    historyCon.prepareStatement(updateQuery);

            updatePs.setString(1, watchedTime);

            updatePs.setString(2, loggedInUser);

            updatePs.setString(3, title);

            updatePs.executeUpdate();

            JOptionPane.showMessageDialog(
                    null,
                    title + " watch time updated"
            );

        } else {

            // Insert New History
            String insertQuery =
                    "INSERT INTO history(username, title, genre, rating, year, watched_time, image) VALUES(?,?,?,?,?,?,?)";

            PreparedStatement insertPs =
                    historyCon.prepareStatement(insertQuery);

            insertPs.setString(1, loggedInUser);

            insertPs.setString(2, title);

            insertPs.setString(3, genre);

            insertPs.setDouble(4, rating);

            insertPs.setInt(5, year);

            insertPs.setString(6, watchedTime);

            insertPs.setString(7, imagePath);

            insertPs.executeUpdate();

            JOptionPane.showMessageDialog(
                    null,
                    title + " added to history"
            );
        }

        historyCon.close();

    } catch (Exception ex) {

        ex.printStackTrace();
    }
});

                // Alignment
                imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                genreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                ratingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                yearLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                watchButton.setAlignmentX(Component.CENTER_ALIGNMENT);

                // Add Components
                card.add(Box.createVerticalStrut(10));

                card.add(imageLabel);

                card.add(Box.createVerticalStrut(10));

                card.add(titleLabel);

                card.add(genreLabel);

                card.add(ratingLabel);

                card.add(yearLabel);

                card.add(Box.createVerticalStrut(10));

                card.add(watchButton);

                card.add(Box.createVerticalStrut(10));

                moviesPanel.add(card);
            }

            con.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}