package app.ui;
import java.awt.*;
import javax.swing.*;
import librarian.ManageBooksPanel;
import librarian.ManageStudentsPanel;
import model.User;
import shared.panels.*;

public class DashboardFrame extends JFrame {
     //encapsulation 
    private User loggedInUser;
    private String username;
    private String role;
    private JPanel contentArea;

public DashboardFrame(User loggedInUser) {

    this.loggedInUser = loggedInUser;
    this.username = loggedInUser.getUsername();
    this.role = loggedInUser.getRole();
    setTitle("BBAU Library Management System");
    setSize(1100, 700);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocationRelativeTo(null);
    setMinimumSize(new Dimension(900, 600));

    setLayout(new BorderLayout());
    getContentPane().setBackground(new Color(34, 34, 38));

    add(createSidebar(), BorderLayout.WEST);

    contentArea = createMainContent();
    add(contentArea, BorderLayout.CENTER);
}

    private JButton createMenuButton(String text) {
    JButton button = new JButton(text);

    button.setFont(new Font("Arial", Font.PLAIN, 15));
    button.setForeground(new Color(225, 222, 215));
    button.setBackground(new Color(34, 34, 38));
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setHorizontalAlignment(SwingConstants.LEFT);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
    button.setPreferredSize(new Dimension(220, 45));

    return button;
}
private JPanel createSidebar() {   //function to create the sidebar panel
    JPanel sidebar = new JPanel();
    sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
    sidebar.setBackground(new Color(28, 28, 32));
    sidebar.setBorder(
        BorderFactory.createEmptyBorder(25, 15, 20, 15)
    );
    sidebar.setPreferredSize(new Dimension(245, 700));

    JLabel brand = new JLabel("BBAU LIBRARY");
    brand.setFont(new Font("Arial", Font.BOLD, 21));
    brand.setForeground(new Color(210, 180, 100));
    brand.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel subtitle = new JLabel("MANAGEMENT SYSTEM");
    subtitle.setFont(new Font("Arial", Font.PLAIN, 11));
    subtitle.setForeground(new Color(175, 171, 162));
    subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

    sidebar.add(brand);
    sidebar.add(Box.createVerticalStrut(5));
    sidebar.add(subtitle);
    sidebar.add(Box.createVerticalStrut(35));

    JLabel menuLabel = new JLabel("MAIN MENU");
    menuLabel.setFont(new Font("Arial", Font.BOLD, 11));
    menuLabel.setForeground(new Color(155, 151, 143));
    menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    sidebar.add(menuLabel);
    sidebar.add(Box.createVerticalStrut(12));
 JButton dashboardButton = createMenuButton("Dashboard");
 dashboardButton.addActionListener(e -> showDashboard());
   sidebar.add(dashboardButton);
   sidebar.add(Box.createVerticalStrut(8));

JButton catalogButton = createMenuButton("Book Catalog");
catalogButton.addActionListener(e -> showBookCatalog());
sidebar.add(catalogButton);


    if (role.equalsIgnoreCase("ADMIN")) {
        sidebar.add(Box.createVerticalStrut(8));
        JButton manageBooksButton = createMenuButton("Manage Books");
manageBooksButton.addActionListener(e -> showManageBooks());
sidebar.add(manageBooksButton);
        sidebar.add(Box.createVerticalStrut(8));
        JButton manageStudentsButton = createMenuButton("Manage Students");
manageStudentsButton.addActionListener(e -> showManageStudents());
sidebar.add(manageStudentsButton);
    }
    
sidebar.add(Box.createVerticalStrut(8));

JButton issueButton = createMenuButton("Issue / Borrow");
issueButton.addActionListener(e -> showIssueBook());
sidebar.add(issueButton);

sidebar.add(Box.createVerticalStrut(8));
JButton returnButton = createMenuButton("Return Books");
returnButton.addActionListener(e -> showReturnBook());
sidebar.add(returnButton);
    JButton finesButton = createMenuButton("Fines & Payments");
finesButton.addActionListener(e -> showFines());
sidebar.add(finesButton);

    sidebar.add(Box.createVerticalGlue());

    JButton logoutButton = createMenuButton("Logout");
logoutButton.setForeground(new Color(210, 180, 100));

logoutButton.addActionListener(e -> {
    int choice = JOptionPane.showConfirmDialog(
        this,
        "Are you sure you want to logout?",
        "Confirm Logout",
        JOptionPane.YES_NO_OPTION
    );

    if (choice == JOptionPane.YES_OPTION) {
        dispose();
        new LoginFrame().setVisible(true);
    }
});
sidebar.add(logoutButton);

    return sidebar;
}
private JPanel createMainContent() {
    JPanel content = new JPanel(new BorderLayout(20, 25));
    content.setBackground(new Color(34, 34, 38));
    content.setBorder(
        BorderFactory.createEmptyBorder(35, 35, 35, 35)
    );

    // Top welcome section
    JPanel header = new JPanel();
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    header.setBackground(new Color(34, 34, 38));

    JLabel welcome = new JLabel("Welcome back, " + username);
    welcome.setFont(new Font("Arial", Font.BOLD, 28));
    welcome.setForeground(new Color(235, 231, 220));

    JLabel description = new JLabel(
        role.equalsIgnoreCase("ADMIN")
            ? "Library Administration Dashboard"
            : "Your Student Library Dashboard"
    );
    description.setFont(new Font("Arial", Font.PLAIN, 14));
    description.setForeground(new Color(175, 171, 162));

    header.add(welcome);
    header.add(Box.createVerticalStrut(10));
    header.add(description);

    content.add(header, BorderLayout.NORTH);

    // Overview section
    JPanel overview = new JPanel(new GridLayout(2, 2, 18, 18));
    overview.setBackground(new Color(34, 34, 38));

    overview.add(createOverviewCard("BOOK CATALOG", "Explore available books"));
    overview.add(createOverviewCard("ISSUED BOOKS", "Track borrowed books"));
    overview.add(createOverviewCard("RETURNS", "Check your return status"));
    overview.add(createOverviewCard("FINES & PAYMENTS", "Review fine records"));

    content.add(overview, BorderLayout.CENTER);

    return content;
}

private JPanel createOverviewCard(String title, String description) {
    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBackground(new Color(45, 45, 50));
    card.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(85, 75, 55)),
            BorderFactory.createEmptyBorder(25, 20, 25, 20)
        )
    );

    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
    titleLabel.setForeground(new Color(210, 180, 100));

    JLabel descriptionLabel = new JLabel(description);
    descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 13));
    descriptionLabel.setForeground(new Color(220, 217, 210));
      
    card.add(titleLabel);
card.add(Box.createVerticalStrut(15));
card.add(descriptionLabel);

// Make the card clickable
card.setCursor(new Cursor(Cursor.HAND_CURSOR));

card.addMouseListener(new java.awt.event.MouseAdapter() {
    @Override
    public void mouseClicked(java.awt.event.MouseEvent e) {

        switch (title) {
            case "BOOK CATALOG":
                showBookCatalog();
                break;

            case "ISSUED BOOKS":
                showReturnBook();
                break;

            case "RETURNS":
                showReturnBook();
                break;

            case "FINES & PAYMENTS":
                showFines();
                break;
        }
    }
});

return card;
}

private void showDashboard() {
    getContentPane().remove(contentArea);

    contentArea = createMainContent();
    add(contentArea, BorderLayout.CENTER);

    revalidate();
    repaint();
}

private void showBookCatalog() {
    getContentPane().remove(contentArea);

    contentArea = new BookCatalogPanel();
    add(contentArea, BorderLayout.CENTER);

    revalidate();
    repaint();
}

private void showIssueBook() {
    getContentPane().remove(contentArea);

    contentArea = new IssueBookPanel();
    add(contentArea, BorderLayout.CENTER);

    revalidate();
    repaint();
}
private void showReturnBook() {
    getContentPane().remove(contentArea);

    contentArea = new ReturnBookPanel();
    add(contentArea, BorderLayout.CENTER);

    revalidate();
    repaint();
}
private void showFines() {
    getContentPane().remove(contentArea);

    contentArea = new FinesPanel();
    add(contentArea, BorderLayout.CENTER);

    revalidate();
    repaint();
}
private void showManageBooks() {
    getContentPane().remove(contentArea);

    contentArea = new ManageBooksPanel();
    add(contentArea, BorderLayout.CENTER);

    revalidate();
    repaint();
}
private void showManageStudents() {
    getContentPane().remove(contentArea);
    contentArea = new ManageStudentsPanel();
    add(contentArea, BorderLayout.CENTER);
    revalidate();
    repaint();
}
}

