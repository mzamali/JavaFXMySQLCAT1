
package org.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PrimaryController {

    @FXML
    private TableView<Actor> actorTable;

    @FXML
    private TableColumn<Actor, Integer> idColumn;

    @FXML
    private TableColumn<Actor, String> firstNameColumn;

    @FXML
    private TableColumn<Actor, String> lastNameColumn;

    @FXML
    private TextField searchField;

    private final ObservableList<Actor> actorList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        loadActors("");
    }

    private void loadActors(String lastName) {
        actorList.clear();

        String sql;

        if (lastName == null || lastName.isBlank()) {
            sql = "SELECT actor_id, first_name, last_name FROM actor ORDER BY actor_id";
        } else {
            sql = "SELECT actor_id, first_name, last_name FROM actor WHERE last_name LIKE ? ORDER BY last_name, first_name";
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (lastName != null && !lastName.isBlank()) {
                ps.setString(1, lastName + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Actor actor = new Actor(
                            rs.getInt("actor_id"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    );

                    actorList.add(actor);
                }
            }

            actorTable.setItems(actorList);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSearch() {
        loadActors(searchField.getText().trim());
    }

    @FXML
    private void handleShowAll() {
        searchField.clear();
        loadActors("");
    }
}
