package com.example.fooddeliveryservice;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.paint.Color;

import java.net.URL;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class AgentEarningsController implements Initializable {

    @FXML private TableView<DeliveryPerson> agentTableView;
    @FXML private TableColumn<DeliveryPerson, Integer> idColumn;
    @FXML private TableColumn<DeliveryPerson, String> nameColumn;
    @FXML private TableColumn<DeliveryPerson, String> phoneColumn;
    @FXML private TableColumn<DeliveryPerson, String> statusColumn;
    @FXML private TableColumn<DeliveryPerson, String> availabilityColumn;
    @FXML private TableColumn<DeliveryPerson, Integer> DeliveriesColumn;
    @FXML private TableColumn<DeliveryPerson, Double> EarningsColumn;
    @FXML private TableColumn<DeliveryPerson, String> lastEarningDateColumn;

    @FXML private TextField searchField;
    @FXML private Label totalAgentsLabel;
    @FXML private Label totalDeliveriesLabel;
    @FXML private Label totalEarningsLabel;
    @FXML private Label recordCountLabel;
    @FXML private Label restaurantNameLabel;

    private ObservableList<DeliveryPerson> agentList = FXCollections.observableArrayList();
    private Restaurant currentRestaurant;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTableColumns();
        setupSearchFilter();
    }

    public void setRestaurant(Restaurant restaurant) {
        this.currentRestaurant = restaurant;
        if (restaurantNameLabel != null) {
            restaurantNameLabel.setText("🏪 " + restaurant.getName());
        }
        loadAgentData();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getId()).asObject());

        nameColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getName()));

        phoneColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getPhone()));

        statusColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus()));

        availabilityColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAvailabilityStatus()));

        DeliveriesColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getTodayDeliveries()).asObject());

        EarningsColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getTodayEarnings()).asObject());

        lastEarningDateColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getLastEarningDate()));



        statusColumn.setCellFactory(col -> new TableCell<DeliveryPerson, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                } else {
                    setText(status);
                    setTextFill("confirmed".equalsIgnoreCase(status) ? Color.GREEN : Color.RED);
                }
            }
        });

        availabilityColumn.setCellFactory(col -> new TableCell<DeliveryPerson, String>() {
            @Override
            protected void updateItem(String availability, boolean empty) {
                super.updateItem(availability, empty);
                if (empty || availability == null) {
                    setText(null);
                } else {
                    setText(availability);
                    setTextFill("Available".equals(availability) ? Color.GREEN : Color.RED);
                }
            }
        });

        EarningsColumn.setCellFactory(col -> new TableCell<DeliveryPerson, Double>() {
            @Override
            protected void updateItem(Double earnings, boolean empty) {
                super.updateItem(earnings, empty);
                if (empty || earnings == null) {
                    setText(null);
                } else {
                    setText(String.format("%,.0f Ks", earnings));
                }
            }
        });
    }

//    @FXML
//    private void settleEarnings() {
//        if (currentRestaurant == null) {
//            showErrorAlert("Error", "No Restaurant Selected", "Please login first.");
//            return;
//        }
//
//        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
//        confirmAlert.setTitle("Confirm Settlement");
//        confirmAlert.setHeaderText("Settle Today's Earnings for " + currentRestaurant.getName());
//        confirmAlert.setContentText("This will record today's earnings in history.\n\n" +
//                "Are you sure you want to proceed?");
//
//        confirmAlert.showAndWait().ifPresent(response -> {
//            if (response == ButtonType.OK) {
//                executeSettlement();
//            }
//        });
//    }

    @FXML
    private void settleEarnings() {
        if (currentRestaurant == null) {
            showErrorAlert("Error", "No Restaurant Selected", "Please login first.");
            return;
        }


        DeliveryPerson selectedAgent = agentTableView.getSelectionModel().getSelectedItem();

        if (selectedAgent == null) {
            showErrorAlert("No Selection", "Please select an agent",
                    "Please select a delivery agent from the table to settle earnings.");
            return;
        }


        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Settlement");
        confirmAlert.setHeaderText("Settle Earnings for " + selectedAgent.getName());
        confirmAlert.setContentText(
                "Agent: " + selectedAgent.getName() + "\n" +
                        "Current Deliveries: " + selectedAgent.getTodayDeliveries() + "\n" +
                        "Current Earnings: " + String.format("%,.0f", selectedAgent.getTodayEarnings()) + " Ks\n\n" +
                        "Are you sure you want to settle this agent's earnings?"
        );

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                executeSettlementForAgent(selectedAgent.getId());
            }
        });
    }


    private void executeSettlementForAgent(int agentId) {
        if (currentRestaurant == null) return;

        String selectSql = "SELECT t.agent_id, uo.id, uo.deli_fee " +
                "FROM transactions t " +
                "INNER JOIN userorder uo ON t.userorder_id = uo.id " +
                "WHERE uo.resName = ? " +
                "AND t.agent_id = ? " +
                "AND t.status = 'Delivered' " +
                "AND NOT EXISTS (" +
                "   SELECT 1 FROM agent_settlement_history h " +
                "   WHERE h.agent_id = t.agent_id " +
                "   AND h.restaurant_name = ? " +
                "   AND FIND_IN_SET(uo.id, h.settled_order_ids) > 0" +
                ")";

        List<Integer> orderIds = new ArrayList<>();
        double totalEarnings = 0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(selectSql)) {

            pstmt.setString(1, currentRestaurant.getName());
            pstmt.setInt(2, agentId);
            pstmt.setString(3, currentRestaurant.getName());

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int orderId = rs.getInt("id");
                double fee = rs.getDouble("deli_fee");
                orderIds.add(orderId);
                totalEarnings += fee;
            }

            if (orderIds.isEmpty()) {
                showInfoAlert("No Data", "No earnings to settle",
                        "This agent has no unsettled deliveries.");
                return;
            }


            String insertSql = "INSERT INTO agent_settlement_history " +
                    "(created_at, agent_id, daily_deliveries, daily_earnings, restaurant_name, settled_order_ids) " +
                    "VALUES (NOW(), ?, ?, ?, ?, ?)";

            String orderIdsStr = orderIds.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, agentId);
                insertStmt.setInt(2, orderIds.size());
                insertStmt.setDouble(3, totalEarnings);
                insertStmt.setString(4, currentRestaurant.getName());
                insertStmt.setString(5, orderIdsStr);
                insertStmt.executeUpdate();
            }


            updateLastEarningDate(Set.of(agentId));

            loadAgentData();
            showInfoAlert("Settlement Complete",
                    "Settlement Successful for Agent",
                    String.format("✅ Agent ID: %d\n📦 Deliveries: %d\n💰 Total: %.0f Ks",
                            agentId, orderIds.size(), totalEarnings));

        } catch (SQLException e) {
            e.printStackTrace();
            showErrorAlert("Settlement Failed", "Database error", e.getMessage());
        }
    }

    @FXML
    private void settleAllEarnings() {
        if (currentRestaurant == null) {
            showErrorAlert("Error", "No Restaurant Selected", "Please login first.");
            return;
        }

        if (agentList.isEmpty()) {
            showErrorAlert("No Data", "No agents to settle", "No agents with unsettled earnings.");
            return;
        }

        int totalAgents = agentList.size();
        int totalDeliveries = agentList.stream().mapToInt(DeliveryPerson::getTodayDeliveries).sum();
        double totalEarnings = agentList.stream().mapToDouble(DeliveryPerson::getTodayEarnings).sum();

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm All Settlement");
        confirmAlert.setHeaderText("Settle ALL Agents' Earnings");
        confirmAlert.setContentText(
                "This will settle earnings for ALL " + totalAgents + " agents.\n\n" +
                        "📦 Total Deliveries: " + totalDeliveries + "\n" +
                        "💰 Total Earnings: " + String.format("%,.0f", totalEarnings) + " Ks\n\n" +
                        "Are you sure you want to proceed?"
        );

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                executeSettlementForAllAgents();
            }
        });
    }

    private void executeSettlementForAllAgents() {
        if (currentRestaurant == null) return;

        String selectSql = "SELECT t.agent_id, uo.id, uo.deli_fee " +
                "FROM transactions t " +
                "INNER JOIN userorder uo ON t.userorder_id = uo.id " +
                "WHERE uo.resName = ? " +
                "AND t.status = 'Delivered' " +
                "AND NOT EXISTS (" +
                "   SELECT 1 FROM agent_settlement_history h " +
                "   WHERE h.agent_id = t.agent_id " +
                "   AND h.restaurant_name = ? " +
                "   AND FIND_IN_SET(uo.id, h.settled_order_ids) > 0" +
                ")";

        Map<Integer, List<Integer>> agentOrdersMap = new HashMap<>();
        Map<Integer, Double> agentEarningsMap = new HashMap<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(selectSql)) {

            pstmt.setString(1, currentRestaurant.getName());
            pstmt.setString(2, currentRestaurant.getName());

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int agentId = rs.getInt("agent_id");
                int orderId = rs.getInt("id");
                double fee = rs.getDouble("deli_fee");

                agentOrdersMap.computeIfAbsent(agentId, k -> new ArrayList<>()).add(orderId);
                agentEarningsMap.put(agentId, agentEarningsMap.getOrDefault(agentId, 0.0) + fee);
            }

            if (agentOrdersMap.isEmpty()) {
                showInfoAlert("No Data", "No earnings to settle", "All deliveries have already been settled.");
                return;
            }

            String insertSql = "INSERT INTO agent_settlement_history " +
                    "(created_at, agent_id, daily_deliveries, daily_earnings, restaurant_name, settled_order_ids) " +
                    "VALUES (NOW(), ?, ?, ?, ?, ?)";

            Set<Integer> settledAgentIds = new HashSet<>();

            for (Map.Entry<Integer, List<Integer>> entry : agentOrdersMap.entrySet()) {
                int agentId = entry.getKey();
                int deliveryCount = entry.getValue().size();
                double earnings = agentEarningsMap.get(agentId);
                String orderIdsStr = entry.getValue().stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));

                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setInt(1, agentId);
                    insertStmt.setInt(2, deliveryCount);
                    insertStmt.setDouble(3, earnings);
                    insertStmt.setString(4, currentRestaurant.getName());
                    insertStmt.setString(5, orderIdsStr);
                    insertStmt.executeUpdate();
                    settledAgentIds.add(agentId);
                }
            }

            if (!settledAgentIds.isEmpty()) {
                updateLastEarningDate(settledAgentIds);
                loadAgentData();
                showInfoAlert("Settlement Complete", "All Agents Settled",
                        String.format("✅ Settled for %d agents\n💰 Total: %.0f Ks",
                                settledAgentIds.size(),
                                agentEarningsMap.values().stream().mapToDouble(Double::doubleValue).sum()));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showErrorAlert("Settlement Failed", "Database error", e.getMessage());
        }
    }


    private void updateLastEarningDate(Set<Integer> agentIds) {
        String updateSql = "UPDATE delivery_person SET last_earning_date = CURDATE() WHERE deliperId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
            for (int agentId : agentIds) {
                pstmt.setInt(1, agentId);
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void viewSettlementHistory() {
        if (currentRestaurant == null) {
            showErrorAlert("Error", "No Restaurant Selected", "Please login first.");
            return;
        }

        StringBuilder history = new StringBuilder();
        history.append("📜 SETTLEMENT HISTORY (Last 7 days)\n");
        history.append("🏪 Restaurant: ").append(currentRestaurant.getName()).append("\n");
        history.append("================================\n\n");

        String sql = "SELECT DATE(h.created_at) as settlement_date, a.name, " +
                "h.daily_deliveries, h.daily_earnings " +
                "FROM agent_settlement_history h " +
                "JOIN delivery_person a ON h.agent_id = a.deliperId " +
                "WHERE h.created_at >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
                "AND h.restaurant_name = ? " +
                "AND a.status = 'confirmed' " +
                "ORDER BY h.created_at DESC, a.name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, currentRestaurant.getName());
            ResultSet rs = pstmt.executeQuery();

            String currentDate = "";
            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                String date = rs.getString("settlement_date");
                if (!date.equals(currentDate)) {
                    currentDate = date;
                    history.append("\n📅 ").append(date).append("\n");
                    history.append("------------------------\n");
                }
                history.append("   • ").append(rs.getString("name"))
                        .append(": ").append(rs.getInt("daily_deliveries"))
                        .append(" deliveries, ").append(String.format("%,.0f", rs.getDouble("daily_earnings")))
                        .append(" Ks\n");
            }

            if (!hasData) {
                history.append("📭 No settlement records found for " + currentRestaurant.getName() + " in the last 7 days.\n\n");
            }

            showInfoAlert("Settlement History", "Daily Settlement Records", history.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            showErrorAlert("Error", "Failed to load history", e.getMessage());
        }
    }

    private void setupSearchFilter() {
        FilteredList<DeliveryPerson> filteredData = new FilteredList<>(agentList, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(agent -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                return agent.getName().toLowerCase().contains(lowerCaseFilter) ||
                        agent.getPhone().toLowerCase().contains(lowerCaseFilter);
            });
            updateRecordCount(filteredData.size());
        });

        SortedList<DeliveryPerson> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(agentTableView.comparatorProperty());
        agentTableView.setItems(sortedData);

        sortedData.addListener((ListChangeListener.Change<? extends DeliveryPerson> c) -> {
            updateRecordCount(sortedData.size());
        });
    }


private void loadAgentData() {
    if (currentRestaurant == null) {
        System.out.println("⚠️ No restaurant selected, cannot load agent data");
        return;
    }


    String sql =
            "SELECT " +
                    "dp.deliperId, " +
                    "dp.name, " +
                    "dp.phone, " +
                    "dp.status, " +
                    "dp.is_ava, " +
                    "dp.last_earning_date, " +
                    "COALESCE(SUM(CASE WHEN t.status = 'Delivered' AND NOT EXISTS (" +
                    "   SELECT 1 FROM agent_settlement_history h " +
                    "   WHERE h.agent_id = dp.deliperId " +
                    "   AND h.restaurant_name = ? " +
                    "   AND FIND_IN_SET(uo.id, h.settled_order_ids) > 0" +
                    ") THEN uo.deli_fee ELSE 0 END), 0) as total_unsettled_earnings, " +
                    "COUNT(DISTINCT CASE WHEN t.status = 'Delivered' AND NOT EXISTS (" +
                    "   SELECT 1 FROM agent_settlement_history h2 " +
                    "   WHERE h2.agent_id = dp.deliperId " +
                    "   AND h2.restaurant_name = ? " +
                    "   AND FIND_IN_SET(uo.id, h2.settled_order_ids) > 0" +
                    ") THEN uo.id END) as total_unsettled_deliveries " +
                    "FROM delivery_person dp " +
                    "LEFT JOIN transactions t ON t.agent_id = dp.deliperId " +
                    "LEFT JOIN userorder uo ON t.userorder_id = uo.id " +
                    "WHERE uo.resName = ? " +
                    "AND dp.status = 'confirmed' " +
                    "AND t.status = 'Delivered' " +  // Delivered ဖြစ်တဲ့ order မှ
                    "GROUP BY dp.deliperId, dp.name, dp.phone, dp.status, dp.is_ava, dp.last_earning_date " +
                    "HAVING total_unsettled_deliveries > 0 OR total_unsettled_earnings > 0 " +
                    "ORDER BY total_unsettled_deliveries DESC";

    agentList.clear();
    int totalDeliveries = 0;
    double totalEarnings = 0;

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setString(1, currentRestaurant.getName());
        pstmt.setString(2, currentRestaurant.getName());
        pstmt.setString(3, currentRestaurant.getName());

        ResultSet rs = pstmt.executeQuery();

        while (rs.next()) {
            DeliveryPerson agent = new DeliveryPerson();
            agent.setId(rs.getInt("deliperId"));
            agent.setName(rs.getString("name"));
            agent.setPhone(rs.getString("phone"));
            agent.setStatus(rs.getString("status"));
            agent.setIsAva(rs.getBoolean("is_ava") ? 1 : 0);

            int todayCount = rs.getInt("total_unsettled_deliveries");
            double todayEarn = rs.getDouble("total_unsettled_earnings");

            agent.setTodayDeliveries(todayCount);
            agent.setTodayEarnings(todayEarn);

            Date lastDate = rs.getDate("last_earning_date");
            agent.setLastEarningDate(lastDate != null ? lastDate.toString() : "No data");

            agentList.add(agent);
            totalDeliveries += todayCount;
            totalEarnings += todayEarn;
        }

        totalAgentsLabel.setText(String.valueOf(agentList.size()));
        totalDeliveriesLabel.setText(String.valueOf(totalDeliveries));
        totalEarningsLabel.setText(String.format("%,.0f Ks", totalEarnings));
        updateRecordCount(agentList.size());

    } catch (SQLException e) {
        e.printStackTrace();
        showErrorAlert("Database Error", "Failed to load agent data", e.getMessage());
    }
}

    private void updateRecordCount(int count) {
        recordCountLabel.setText("Showing " + count + " records");
    }

    @FXML
    private void refreshData() {
        loadAgentData();
        showInfoAlert("Refreshed", "Data has been refreshed", "");
    }


    @FXML
    private void viewFullReport() {
        if (currentRestaurant == null) return;

        StringBuilder report = new StringBuilder();
        report.append("📋 COMPLETE AGENT EARNINGS REPORT\n");
        report.append("🏪 Restaurant: ").append(currentRestaurant.getName()).append("\n");
        report.append("================================\n\n");

        for (DeliveryPerson agent : agentList) {
            report.append("👤 ").append(agent.getName()).append(" (ID: ").append(agent.getId()).append(")\n");
            report.append("   📞 ").append(agent.getPhone()).append("\n");
            report.append("   🚚 Today: ").append(agent.getTodayDeliveries()).append(" deliveries\n");
            report.append("   💰 Today Earnings: ").append(String.format("%,.0f", agent.getTodayEarnings())).append(" Ks\n");
            report.append("   📅 Last Earning Date: ").append(agent.getLastEarningDate()).append("\n");
            report.append("   ---------------------------------\n\n");
        }

        showInfoAlert("Full Earnings Report", "All Agents Report", report.toString());
    }

    private void showInfoAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showErrorAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}


