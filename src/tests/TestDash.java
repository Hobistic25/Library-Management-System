package tests;

import app.ui.DashboardFrame;
import model.Librarian;

public class TestDash {

    public static void main(String[] args) {

        Librarian librarian = new Librarian(
                1, "Librarian"
        );

        new DashboardFrame(librarian).setVisible(true);
    }
}