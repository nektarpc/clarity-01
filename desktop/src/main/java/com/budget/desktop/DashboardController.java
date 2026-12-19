package com.budget.desktop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class DashboardController {
    @FXML private Label welcomeLabel;
    @FXML private Label monthLabel;
    @FXML private Label incomeLabel;
    @FXML private Label expensesLabel;
    @FXML private Label balanceLabel;
    @FXML private ListView<TransactionOption> recentList;
    @FXML private ComboBox<String> typeBox;
    @FXML private ComboBox<CategoryOption> categoryBox;
    @FXML private ComboBox<HouseholdOption> transactionHouseholdBox;
    @FXML private TextField amountField;
    @FXML private TextField descriptionField;
    @FXML private DatePicker datePicker;
    @FXML private Label formStatus;
    @FXML private Button saveButton;
    @FXML private TabPane sections;
    @FXML private ComboBox<CategoryOption> budgetCategoryBox;
    @FXML private ComboBox<HouseholdOption> budgetHouseholdBox;
    @FXML private TextField budgetLimitField;
    @FXML private DatePicker budgetMonthPicker;
    @FXML private ListView<BudgetOption> budgetList;
    @FXML private Label budgetStatus;
    @FXML private TextField goalTitleField;
    @FXML private TextField goalTargetField;
    @FXML private DatePicker goalDeadlinePicker;
    @FXML private ListView<GoalOption> goalList;
    @FXML private ComboBox<HouseholdOption> goalHouseholdBox;
    @FXML private TextField contributionField;
    @FXML private Label goalStatus;
    @FXML private TextField householdNameField;
    @FXML private TextField memberEmailField;
    @FXML private ComboBox<HouseholdOption> householdBox;
    @FXML private ListView<MemberOption> memberList;
    @FXML private Label familyStatus;
    @FXML private Label analyticsStatus;
    @FXML private TextArea reportSummary;
    @FXML private Label reportStatus;
    @FXML private PieChart expenseChart;
    @FXML private BarChart<String, Number> comparisonChart;
    private final ObjectMapper json = new ObjectMapper();
    private Long editingTransactionId;
    private Long pendingCategoryId;
    private Long editingBudgetId;
    private Long pendingBudgetCategoryId;
    private Long editingGoalId;

    @FXML
    private void initialize() {
        typeBox.setItems(FXCollections.observableArrayList("INCOME", "EXPENSE"));
        typeBox.getSelectionModel().select("EXPENSE");
        typeBox.valueProperty().addListener((observable, oldValue, newValue) -> loadCategories(newValue));
        datePicker.setValue(LocalDate.now());
        budgetMonthPicker.setValue(LocalDate.now().withDayOfMonth(1));
        goalDeadlinePicker.setValue(LocalDate.now().plusMonths(6));
        loadCategories("EXPENSE");
        loadBudgetCategories();
        loadDashboard();
        loadBudgets();
        loadGoals();
        loadHouseholds();
        householdBox.valueProperty().addListener((observable, oldValue, newValue) -> { if (newValue != null) loadMembers(newValue.id()); });
        loadMonthlyReport();
        loadCharts();
    }

    public void setDisplayName(String name) { welcomeLabel.setText("Welcome, " + name); }

    @FXML
    private void saveTransaction() {
        try {
            if (categoryBox.getValue() == null) { formStatus.setText("Choose a category first."); return; }
            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            if (amount.signum() <= 0 || datePicker.getValue() == null || descriptionField.getText().isBlank()) {
                formStatus.setText("Enter a positive amount, description, and date."); return;
            }
            Map<String, Object> data = new HashMap<>();
            data.put("type", typeBox.getValue()); data.put("amount", amount);
            data.put("description", descriptionField.getText().trim()); data.put("transactionDate", datePicker.getValue().toString());
            data.put("categoryId", categoryBox.getValue().id());
            data.put("householdId", transactionHouseholdBox.getValue()==null?null:transactionHouseholdBox.getValue().id());
            saveButton.setDisable(true); formStatus.setText("Saving...");
            var save = editingTransactionId == null ? ApiClient.post("/api/transactions", data) : ApiClient.put("/api/transactions/" + editingTransactionId, data);
            save.whenComplete((response, error) -> Platform.runLater(() -> {
                saveButton.setDisable(false);
                if (error != null) { formStatus.setText("Could not reach the backend."); return; }
                if (response.statusCode() == 201 || response.statusCode() == 200) {
                    amountField.clear(); descriptionField.clear(); datePicker.setValue(LocalDate.now());
                    editingTransactionId = null; saveButton.setText("Save transaction");
                    formStatus.setText("Transaction saved."); loadDashboard();
                } else formStatus.setText("Could not save transaction (HTTP " + response.statusCode() + ").");
            }));
        } catch (NumberFormatException exception) {
            formStatus.setText("Enter the amount as a number, for example 25.50.");
        }
    }

    @FXML private void editSelectedTransaction() {
        TransactionOption row=recentList.getSelectionModel().getSelectedItem();if(row==null){formStatus.setText("Select a transaction first.");return;}
        editingTransactionId=row.id();pendingCategoryId=row.categoryId();typeBox.setValue(row.type());amountField.setText(row.amount().toPlainString());
        descriptionField.setText(row.description());datePicker.setValue(LocalDate.parse(row.date()));saveButton.setText("Update transaction");
        transactionHouseholdBox.setValue(null);if(row.householdId()!=null)for(HouseholdOption option:transactionHouseholdBox.getItems())if(option.id()==row.householdId()){transactionHouseholdBox.setValue(option);break;}
        loadCategories(row.type());formStatus.setText("Editing selected transaction.");
    }
    @FXML private void deleteSelectedTransaction() {
        TransactionOption row=recentList.getSelectionModel().getSelectedItem();if(row==null){formStatus.setText("Select a transaction first.");return;}
        ApiClient.delete("/api/transactions/"+row.id()).whenComplete((response,error)->Platform.runLater(()->{
            if(error!=null){formStatus.setText("Backend connection failed.");return;}if(response.statusCode()==204){formStatus.setText("Transaction deleted.");loadDashboard();}
            else formStatus.setText("Could not delete transaction (HTTP "+response.statusCode()+").");}));
    }

    @FXML
    private void signOut() {
        ApiClient.setAccessToken(null);
        try {
            javafx.scene.Parent view = javafx.fxml.FXMLLoader.load(getClass().getResource("/com/budget/desktop/main-view.fxml"));
            welcomeLabel.getScene().setRoot(view);
        } catch (Exception exception) { formStatus.setText("Could not return to sign in."); }
    }

    @FXML private void showOverview() { sections.getSelectionModel().select(0); }
    @FXML private void showBudgets() { sections.getSelectionModel().select(1); loadBudgets(); }
    @FXML private void showGoals() { sections.getSelectionModel().select(2); loadGoals(); }
    @FXML private void showFamily() { sections.getSelectionModel().select(3); loadHouseholds(); }
    @FXML private void showAnalytics() { sections.getSelectionModel().select(4); loadMonthlyReport(); }
    @FXML private void showReports() { sections.getSelectionModel().select(5); loadMonthlyReport(); }
    @FXML private void showSettings() { sections.getSelectionModel().select(6); }

    @FXML private void createBudget() {
        try {
            BigDecimal limit = new BigDecimal(budgetLimitField.getText().trim());
            if (limit.signum() <= 0 || budgetMonthPicker.getValue() == null) throw new IllegalArgumentException();
            Map<String,Object> body = new HashMap<>();
            body.put("month", budgetMonthPicker.getValue().withDayOfMonth(1).toString());
            body.put("spendingLimit", limit);
            body.put("categoryId", budgetCategoryBox.getValue() == null ? null : budgetCategoryBox.getValue().id());
            body.put("householdId", budgetHouseholdBox.getValue()==null?null:budgetHouseholdBox.getValue().id());
            var save=editingBudgetId==null?ApiClient.post("/api/budgets",body):ApiClient.put("/api/budgets/"+editingBudgetId,body);
            save.whenComplete((response,error)->Platform.runLater(()->{
                if(error!=null){budgetStatus.setText("Backend connection failed.");return;}
                if(response.statusCode()==201||response.statusCode()==200){budgetStatus.setText("Budget saved.");budgetLimitField.clear();editingBudgetId=null;loadBudgets();}
                else budgetStatus.setText("Could not save budget (HTTP "+response.statusCode()+").");
            }));
        } catch(Exception e){budgetStatus.setText("Enter a positive limit and choose a month.");}
    }
    @FXML private void deleteSelectedBudget(){BudgetOption b=budgetList.getSelectionModel().getSelectedItem();if(b==null){budgetStatus.setText("Select a budget first.");return;}ApiClient.delete("/api/budgets/"+b.id()).whenComplete((response,error)->Platform.runLater(()->{if(error!=null){budgetStatus.setText("Backend connection failed.");return;}if(response.statusCode()==204){budgetStatus.setText("Budget deleted.");loadBudgets();}else budgetStatus.setText("Could not delete budget.");}));}
    @FXML private void editSelectedBudget(){BudgetOption b=budgetList.getSelectionModel().getSelectedItem();if(b==null){budgetStatus.setText("Select a budget first.");return;}editingBudgetId=b.id();budgetMonthPicker.setValue(LocalDate.parse(b.month()));budgetLimitField.setText(b.limit().toPlainString());pendingBudgetCategoryId=b.categoryId();budgetHouseholdBox.setValue(null);if(b.householdId()!=null)for(HouseholdOption h:budgetHouseholdBox.getItems())if(h.id()==b.householdId()){budgetHouseholdBox.setValue(h);break;}loadBudgetCategories();budgetStatus.setText("Editing selected budget.");}

    @FXML private void createGoal() {
        try {
            BigDecimal target=new BigDecimal(goalTargetField.getText().trim());
            if(target.signum()<=0||goalTitleField.getText().isBlank())throw new IllegalArgumentException();
            GoalOption selected=editingGoalId==null?null:goalList.getItems().stream().filter(g->g.id()==editingGoalId).findFirst().orElse(null);
            Map<String,Object> body=new HashMap<>();body.put("title",goalTitleField.getText().trim());body.put("targetAmount",target);body.put("description",selected==null?"":selected.description());
            body.put("deadline",goalDeadlinePicker.getValue()==null?null:goalDeadlinePicker.getValue().toString());
            body.put("householdId",goalHouseholdBox.getValue()==null?null:goalHouseholdBox.getValue().id());
            var save=editingGoalId==null?ApiClient.post("/api/goals",body):ApiClient.put("/api/goals/"+editingGoalId,body);
            save.whenComplete((response,error)->Platform.runLater(()->{
                if(error!=null){goalStatus.setText("Backend connection failed.");return;}
                if(response.statusCode()==201||response.statusCode()==200){goalStatus.setText("Savings goal saved.");goalTitleField.clear();goalTargetField.clear();editingGoalId=null;loadGoals();}
                else goalStatus.setText("Could not create goal (HTTP "+response.statusCode()+").");
            }));
        }catch(Exception e){goalStatus.setText("Enter a title and positive target amount.");}
    }
    @FXML private void deleteSelectedGoal(){GoalOption g=goalList.getSelectionModel().getSelectedItem();if(g==null){goalStatus.setText("Select a goal first.");return;}ApiClient.delete("/api/goals/"+g.id()).whenComplete((response,error)->Platform.runLater(()->{if(error!=null){goalStatus.setText("Backend connection failed.");return;}if(response.statusCode()==204){goalStatus.setText("Goal deleted.");loadGoals();}else goalStatus.setText("Could not delete goal.");}));}
    @FXML private void editSelectedGoal(){GoalOption g=goalList.getSelectionModel().getSelectedItem();if(g==null){goalStatus.setText("Select a goal first.");return;}editingGoalId=g.id();goalTitleField.setText(g.title());goalTargetField.setText(g.target().toPlainString());goalDeadlinePicker.setValue(g.deadline()==null?null:LocalDate.parse(g.deadline()));goalHouseholdBox.setValue(null);if(g.householdId()!=null)for(HouseholdOption h:goalHouseholdBox.getItems())if(h.id()==g.householdId()){goalHouseholdBox.setValue(h);break;}goalStatus.setText("Editing selected goal.");}

    @FXML private void addContribution() {
        GoalOption goal=goalList.getSelectionModel().getSelectedItem();if(goal==null){goalStatus.setText("Select a goal first.");return;}
        try { BigDecimal amount=new BigDecimal(contributionField.getText().trim());if(amount.signum()<=0)throw new IllegalArgumentException();
            ApiClient.post("/api/goals/"+goal.id()+"/contributions",Map.of("amount",amount)).whenComplete((response,error)->Platform.runLater(()->{
                if(error!=null){goalStatus.setText("Backend connection failed.");return;}
                if(response.statusCode()==200){goalStatus.setText("Contribution added.");contributionField.clear();loadGoals();}
                else goalStatus.setText("Could not add contribution (HTTP "+response.statusCode()+").");
            }));
        }catch(Exception e){goalStatus.setText("Enter a positive contribution amount.");}
    }

    @FXML private void createHousehold() {
        if(householdNameField.getText().isBlank()){familyStatus.setText("Enter a household name.");return;}
        ApiClient.post("/api/households",Map.of("name",householdNameField.getText().trim())).whenComplete((response,error)->Platform.runLater(()->{
            if(error!=null){familyStatus.setText("Backend connection failed.");return;}
            if(response.statusCode()==201){familyStatus.setText("Household created.");householdNameField.clear();loadHouseholds();}
            else familyStatus.setText("Could not create household (HTTP "+response.statusCode()+").");
        }));
    }

    @FXML private void addHouseholdMember() {
        HouseholdOption household=householdBox.getValue();if(household==null){familyStatus.setText("Create or select a household first.");return;}
        ApiClient.post("/api/households/"+household.id()+"/members",Map.of("email",memberEmailField.getText().trim())).whenComplete((response,error)->Platform.runLater(()->{
            if(error!=null){familyStatus.setText("Backend connection failed.");return;}
            if(response.statusCode()==201){familyStatus.setText("Member added.");memberEmailField.clear();loadMembers(household.id());}
            else familyStatus.setText("Could not add member (HTTP "+response.statusCode()+"). Check that the user is registered and you are an admin.");
        }));
    }
    @FXML private void removeHouseholdMember(){HouseholdOption h=householdBox.getValue();MemberOption m=memberList.getSelectionModel().getSelectedItem();if(h==null||m==null){familyStatus.setText("Select a household member first.");return;}ApiClient.delete("/api/households/"+h.id()+"/members/"+m.id()).whenComplete((response,error)->Platform.runLater(()->{if(error!=null){familyStatus.setText("Backend connection failed.");return;}if(response.statusCode()==204){familyStatus.setText("Member removed.");loadMembers(h.id());}else familyStatus.setText("Could not remove member (HTTP "+response.statusCode()+"). Only a household admin can remove members.");}));}

    @FXML private void refreshReport(){loadMonthlyReport();loadCharts();}
    @FXML private void exportCsv(){exportReport("/api/reports/export/csv","CSV report","csv");}
    @FXML private void exportPdf(){exportReport("/api/reports/export/pdf","PDF report","pdf");}

    private void loadBudgetCategories(){ApiClient.get("/api/categories?type=EXPENSE").whenComplete((response,error)->{if(error!=null||response.statusCode()!=200)return;try{var list=FXCollections.<CategoryOption>observableArrayList();for(JsonNode n:json.readTree(response.body()))list.add(new CategoryOption(n.path("id").asLong(),n.path("name").asText()));Platform.runLater(()->{budgetCategoryBox.setItems(list);if(pendingBudgetCategoryId!=null){for(CategoryOption option:list)if(option.id()==pendingBudgetCategoryId){budgetCategoryBox.setValue(option);break;}pendingBudgetCategoryId=null;}});}catch(Exception ignored){}});}
    private void loadBudgets(){ApiClient.get("/api/budgets").whenComplete((response,error)->Platform.runLater(()->{if(error!=null){budgetStatus.setText("Could not load budgets.");return;}if(response.statusCode()!=200){budgetStatus.setText("Budget request failed (HTTP "+response.statusCode()+").");return;}try{var rows=FXCollections.<BudgetOption>observableArrayList();for(JsonNode n:json.readTree(response.body())){String label=n.path("month").asText()+" | "+n.path("categoryName").asText()+" | limit "+currency(n.path("spendingLimit").decimalValue())+" | spent "+currency(n.path("spent").decimalValue())+" | remaining "+currency(n.path("remaining").decimalValue())+(n.path("warning").asBoolean()?" - LIMIT NEAR/EXCEEDED":"");rows.add(new BudgetOption(n.path("id").asLong(),label,n.path("month").asText(),n.path("categoryId").isNull()?null:n.path("categoryId").asLong(),n.path("spendingLimit").decimalValue(),n.path("householdId").isNull()?null:n.path("householdId").asLong()));}budgetList.setItems(rows);}catch(Exception e){budgetStatus.setText("Could not read budgets.");}}));}
    private void loadGoals(){ApiClient.get("/api/goals").whenComplete((response,error)->Platform.runLater(()->{if(error!=null||response.statusCode()!=200)return;try{var rows=FXCollections.<GoalOption>observableArrayList();for(JsonNode n:json.readTree(response.body()))rows.add(new GoalOption(n.path("id").asLong(),n.path("title").asText(),n.path("currentSavedAmount").decimalValue(),n.path("targetAmount").decimalValue(),n.path("progressPercent").decimalValue(),n.path("status").asText(),n.path("description").asText(""),n.path("deadline").isNull()?null:n.path("deadline").asText(),n.path("householdId").isNull()?null:n.path("householdId").asLong()));goalList.setItems(rows);}catch(Exception e){goalStatus.setText("Could not read savings goals.");}}));}
    private void loadHouseholds(){ApiClient.get("/api/households").whenComplete((response,error)->Platform.runLater(()->{if(error!=null||response.statusCode()!=200)return;try{var rows=FXCollections.<HouseholdOption>observableArrayList();for(JsonNode n:json.readTree(response.body()))rows.add(new HouseholdOption(n.path("id").asLong(),n.path("name").asText()));householdBox.setItems(FXCollections.observableArrayList(rows));budgetHouseholdBox.setItems(FXCollections.observableArrayList(rows));goalHouseholdBox.setItems(FXCollections.observableArrayList(rows));transactionHouseholdBox.setItems(FXCollections.observableArrayList(rows));if(!rows.isEmpty()&&householdBox.getValue()==null)householdBox.getSelectionModel().selectFirst();}catch(Exception e){familyStatus.setText("Could not read households.");}}));}
    private void loadMembers(long householdId){ApiClient.get("/api/households/"+householdId+"/members").whenComplete((response,error)->Platform.runLater(()->{if(error!=null){familyStatus.setText("Could not load members.");return;}if(response.statusCode()!=200){familyStatus.setText("Member list unavailable (HTTP "+response.statusCode()+").");return;}try{var rows=FXCollections.<MemberOption>observableArrayList();for(JsonNode n:json.readTree(response.body()))rows.add(new MemberOption(n.path("id").asLong(),n.path("displayName").asText(),n.path("email").asText(),n.path("role").asText()));memberList.setItems(rows);}catch(Exception ignored){}}));}
    private void loadMonthlyReport(){ApiClient.get("/api/reports/monthly").whenComplete((response,error)->Platform.runLater(()->{if(error!=null){analyticsStatus.setText("Could not reach the report service.");return;}if(response.statusCode()!=200){analyticsStatus.setText("Report request failed (HTTP "+response.statusCode()+").");return;}try{JsonNode n=json.readTree(response.body());reportSummary.setText("Month: "+n.path("month").asText()+"\nIncome: "+currency(n.path("income").decimalValue())+"\nExpenses: "+currency(n.path("expenses").decimalValue())+"\nBalance: "+currency(n.path("balance").decimalValue())+"\nSavings rate: "+n.path("savingsPercentage").asText()+"%\nAverage daily expenses: "+currency(n.path("averageDailyExpenses").decimalValue())+"\nHighest expense category: "+n.path("highestExpenseCategory").asText()+"\nPrevious month income: "+currency(n.path("previousMonthIncome").decimalValue())+"\nPrevious month expenses: "+currency(n.path("previousMonthExpenses").decimalValue()));}catch(Exception e){analyticsStatus.setText("Could not read report.");}}));}
    private void exportReport(String path,String title,String extension){ApiClient.getBytes(path).whenComplete((response,error)->Platform.runLater(()->{if(error!=null||response.statusCode()!=200){reportStatus.setText("Report export failed.");return;}FileChooser chooser=new FileChooser();chooser.setTitle("Save "+title);chooser.setInitialFileName("budget-report."+extension);var file=chooser.showSaveDialog((Stage)welcomeLabel.getScene().getWindow());if(file==null)return;try{java.nio.file.Files.write(file.toPath(),response.body());reportStatus.setText(title+" saved.");}catch(Exception e){reportStatus.setText("Could not save report file.");}}));}

    private void loadCharts(){ApiClient.get("/api/reports/monthly").whenComplete((response,error)->Platform.runLater(()->{if(error!=null||response.statusCode()!=200)return;try{JsonNode report=json.readTree(response.body());var slices=FXCollections.<PieChart.Data>observableArrayList();for(JsonNode item:report.path("categoryBreakdown"))slices.add(new PieChart.Data(item.path("category").asText(),item.path("amount").decimalValue().doubleValue()));expenseChart.setData(slices);comparisonChart.getData().clear();XYChart.Series<String,Number> current=new XYChart.Series<>();current.setName("This month");current.getData().add(new XYChart.Data<>("Income",report.path("income").decimalValue().doubleValue()));current.getData().add(new XYChart.Data<>("Expenses",report.path("expenses").decimalValue().doubleValue()));XYChart.Series<String,Number> previous=new XYChart.Series<>();previous.setName("Previous month");previous.getData().add(new XYChart.Data<>("Income",report.path("previousMonthIncome").decimalValue().doubleValue()));previous.getData().add(new XYChart.Data<>("Expenses",report.path("previousMonthExpenses").decimalValue().doubleValue()));comparisonChart.getData().addAll(current,previous);}catch(Exception ignored){}}));}

    private void loadCategories(String type) {
        if (type == null) return;
        ApiClient.get("/api/categories?type=" + type).whenComplete((response, error) -> {
            if (error != null || response.statusCode() != 200) return;
            try {
                var array = json.readTree(response.body());
                var options = FXCollections.<CategoryOption>observableArrayList();
                for (JsonNode item : array) options.add(new CategoryOption(item.path("id").asLong(), item.path("name").asText()));
                Platform.runLater(() -> {categoryBox.setItems(options);if(pendingCategoryId!=null){for(CategoryOption option:options)if(option.id()==pendingCategoryId){categoryBox.setValue(option);break;}pendingCategoryId=null;}});
            } catch (Exception ignored) { }
        });
    }

    private void loadDashboard() {
        ApiClient.get("/api/dashboard").whenComplete((response, error) -> Platform.runLater(() -> {
            if (error != null) { formStatus.setText("Dashboard connection failed."); return; }
            if (response.statusCode() != 200) { formStatus.setText("Dashboard request failed (HTTP " + response.statusCode() + ")."); return; }
            try {
                JsonNode data = json.readTree(response.body());
                monthLabel.setText(data.path("month").asText());
                incomeLabel.setText(currency(data.path("income").decimalValue()));
                expensesLabel.setText(currency(data.path("expenses").decimalValue()));
                balanceLabel.setText(currency(data.path("balance").decimalValue()));
                var recent = FXCollections.<TransactionOption>observableArrayList();
                for (JsonNode item : data.path("recentTransactions")) {
                    recent.add(new TransactionOption(item.path("id").asLong(),item.path("type").asText(),item.path("categoryId").asLong(),item.path("amount").decimalValue(),item.path("description").asText(),item.path("transactionDate").asText(),item.path("categoryName").asText(),item.path("householdId").isNull()?null:item.path("householdId").asLong()));
                }
                recentList.setItems(recent);
            } catch (Exception exception) { formStatus.setText("Could not read dashboard data."); }
        }));
    }

    private String currency(BigDecimal value) { return "€ " + value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString(); }
    private record CategoryOption(long id, String name) { @Override public String toString() { return name; } }
    private record GoalOption(long id,String title,BigDecimal saved,BigDecimal target,BigDecimal progress,String status,String description,String deadline,Long householdId){@Override public String toString(){return title+" - "+saved+" / "+target+" ("+progress+"%) - "+status;}}
    private record HouseholdOption(long id,String name){@Override public String toString(){return name;}}
    private record MemberOption(long id,String displayName,String email,String role){@Override public String toString(){return displayName+" | "+email+" | "+role;}}
    private record BudgetOption(long id,String label,String month,Long categoryId,BigDecimal limit,Long householdId){@Override public String toString(){return label;}}
    private record TransactionOption(long id,String type,long categoryId,BigDecimal amount,String description,String date,String categoryName,Long householdId){@Override public String toString(){return date+" | "+categoryName+" | "+type+" | "+currencyLabel(amount)+" | "+description+(householdId==null?"":" | Shared");}private static String currencyLabel(BigDecimal n){return "EUR "+n.setScale(2,java.math.RoundingMode.HALF_UP).toPlainString();}}
}
