package ui;

import enums.BookingStatus;
import fileio.FileHandler;
import model.Booking;
import model.Bus;
import model.Route;
import service.BookingManager;
import service.BusFleet;
import threads.BookingThread;
import threads.CancellationThread;
import threads.FileWriterThread;
import threads.WaitlistNotifier;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainApp extends Application {

    // ── Services ──────────────────────────────────────────────────────────────
    private BusFleet       busFleet;
    private BookingManager bookingManager;
    private WaitlistNotifier waitlistNotifier;
    private FileWriterThread fileWriterThread;

    // ── Live UI references (for cross-tab refresh) ─────────────────────────────
    private VBox                       dashboardStats;
    private TableView<BusRow>          searchTable;
    private ComboBox<String>           bookBusCombo;
    private TableView<BookingRow>      myBookingsTable;
    private ObservableList<BusRow>     searchItems   = FXCollections.observableArrayList();
    private ObservableList<BookingRow> bookingItems  = FXCollections.observableArrayList();

    // ── Colour palette ────────────────────────────────────────────────────────
    private static final String BG       = "#0f0f1a";
    private static final String CARD     = "#16213e";
    private static final String CARD2    = "#1a1a2e";
    private static final String ACCENT   = "#6c63ff";
    private static final String ACCENT2  = "#a29bfe";
    private static final String TEXT     = "#e2e8f0";
    private static final String MUTED    = "#8892b0";
    private static final String SUCCESS  = "#00d97e";
    private static final String DANGER   = "#ff4757";
    private static final String WARNING  = "#ffa502";
    private static final String INPUT_BG = "#0d0d1a";

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public void start(Stage stage) {
        busFleet       = new BusFleet();
        bookingManager = new BookingManager();

        FileHandler.loadBookings(bookingManager);
        seedData();

        waitlistNotifier = new WaitlistNotifier(bookingManager);
        fileWriterThread = new FileWriterThread(bookingManager);
        waitlistNotifier.start();
        fileWriterThread.start();

        // ── Tab pane ──────────────────────────────────────────────────────
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color:" + BG + ";-fx-tab-min-width:130px;");

        Tab tDash   = makeTab("  \uD83C\uDFE0  Dashboard",   buildDashboard());
        Tab tSearch = makeTab("  \uD83D\uDD0D  Search",      buildSearch());
        Tab tBook   = makeTab("  \uD83C\uDFAB  Book Ticket", buildBooking());
        Tab tMine   = makeTab("  \uD83D\uDCCB  My Bookings", buildMyBookings());
        Tab tManage = makeTab("  \u2699  Manage Buses",      buildManageBuses());

        // Refresh My Bookings table each time the tab is opened
        tMine.setOnSelectionChanged(e -> { if (tMine.isSelected()) refreshBookingTable(); });

        tabs.getTabs().addAll(tDash, tSearch, tBook, tMine, tManage);

        Scene scene = new Scene(tabs, 1180, 760);
        scene.setFill(Color.web(BG));

        stage.setTitle("\uD83D\uDE8C  BRS — Bus Ticket Reservation System");
        stage.setScene(scene);
        stage.setMinWidth(960);
        stage.setMinHeight(660);
        stage.show();

        // Save + export on close
        stage.setOnCloseRequest(e -> {
            FileHandler.saveBookings(bookingManager);
            FileHandler.exportReport(bookingManager);
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SEED DATA  —  6 pre-loaded buses across 5 routes
    // ─────────────────────────────────────────────────────────────────────────
    private void seedData() {
        if (!busFleet.getBusList().isEmpty()) return;   // don't re-seed after reload

        Route r1 = new Route("R001", "Mumbai",    "Pune",        150,  3);
        Route r2 = new Route("R002", "Delhi",     "Agra",        200,  4);
        Route r3 = new Route("R003", "Bangalore", "Chennai",     350,  6);
        Route r4 = new Route("R004", "Mumbai",    "Goa",         600, 10);
        Route r5 = new Route("R005", "Hyderabad", "Vijayawada",  270,  5);

        busFleet.addBus(new Bus("BUS001","Shivneri Express", 40, 350.0, r1,
                LocalDateTime.of(2026,4,5, 6, 0),"MSRTC"));
        busFleet.addBus(new Bus("BUS002","Volvo Luxury",     36, 499.0, r1,
                LocalDateTime.of(2026,4,5,10,30),"RedBus"));
        busFleet.addBus(new Bus("BUS003","Taj Express",      45, 280.0, r2,
                LocalDateTime.of(2026,4,5, 7, 0),"UPSRTC"));
        busFleet.addBus(new Bus("BUS004","KPN Travels",      40, 750.0, r3,
                LocalDateTime.of(2026,4,5,20, 0),"KPN"));
        busFleet.addBus(new Bus("BUS005","Goa Cruiser",      32, 950.0, r4,
                LocalDateTime.of(2026,4,6,22, 0),"VRL"));
        busFleet.addBus(new Bus("BUS006","Pallavi Deluxe",   44, 420.0, r5,
                LocalDateTime.of(2026,4,5, 8,30),"TSRTC"));
    }

    // =========================================================================
    // TAB 1 — DASHBOARD
    // =========================================================================
    private Node buildDashboard() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:" + BG + ";-fx-border-color:transparent;");

        VBox root = new VBox(28);
        root.setPadding(new Insets(36, 36, 36, 36));
        root.setStyle("-fx-background-color:" + BG + ";");

        Label heading = lbl("Bus Ticket Reservation System", 30, FontWeight.BOLD, ACCENT);
        Label sub     = lbl("Live fleet and booking overview", 14, FontWeight.NORMAL, MUTED);

        dashboardStats = new VBox(20);
        rebuildDashStats();

        root.getChildren().addAll(heading, sub, dashboardStats);
        scroll.setContent(root);
        return scroll;
    }

    private void rebuildDashStats() {
        dashboardStats.getChildren().clear();

        long confirmed  = bookingManager.countByStatus(BookingStatus.CONFIRMED);
        long cancelled  = bookingManager.countByStatus(BookingStatus.CANCELLED);
        long waitlisted = bookingManager.countByStatus(BookingStatus.WAITLISTED);
        long total      = bookingManager.getAllBookings().size();
        double revenue  = bookingManager.totalRevenue();
        int buses       = busFleet.getBusList().size();
        int avail       = busFleet.getTotalAvailableSeats();

        // ── Stat cards ──────────────────────────────────────────────────────
        HBox row1 = new HBox(16);
        HBox row2 = new HBox(16);

        row1.getChildren().addAll(
            statCard("Total Buses",     String.valueOf(buses),     "#6c63ff","🚌"),
            statCard("Total Bookings",  String.valueOf(total),     "#00d97e","🎫"),
            statCard("Confirmed",       String.valueOf(confirmed), "#00d97e","✅"),
            statCard("Waitlisted",      String.valueOf(waitlisted),"#ffa502","⏳")
        );
        row2.getChildren().addAll(
            statCard("Cancelled",       String.valueOf(cancelled), "#ff4757","❌"),
            statCard("Avail. Seats",    String.valueOf(avail),     "#00b4d8","💺"),
            statCard("Revenue (Rs.)",   String.format("%.0f",revenue),"#f9ca24","💰"),
            statCard("Routes",          String.valueOf(busFleet.getRouteMap().size()),"#a29bfe","🗺️")
        );

        // ── Fleet summary table ──────────────────────────────────────────────
        Label ftitle = lbl("Fleet Summary", 18, FontWeight.BOLD, TEXT);

        TableView<BusRow> fleetTable = new TableView<>();
        fleetTable.setStyle(tableCSS());
        fleetTable.setMaxHeight(260);
        fleetTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        fleetTable.getColumns().addAll(
            col("Bus ID",    "busId",    90),
            col("Name",      "name",    175),
            col("Operator",  "operator",100),
            col("Route",     "route",   230),
            col("Departure", "departure",160),
            col("Fare ₹",    "fare",     80),
            col("Available", "available", 90),
            col("Status",    "status",   100)
        );

        ObservableList<BusRow> rows = FXCollections.observableArrayList();
        for (Bus b : busFleet.getBusList()) rows.add(new BusRow(b));
        fleetTable.setItems(rows);
        fleetTable.setPlaceholder(new Label("No buses in fleet."));

        dashboardStats.getChildren().addAll(row1, row2, ftitle, fleetTable);
    }

    // =========================================================================
    // TAB 2 — SEARCH
    // =========================================================================
    private Node buildSearch() {
        VBox root = new VBox(22);
        root.setPadding(new Insets(36));
        root.setStyle("-fx-background-color:" + BG + ";");

        Label heading = lbl("Search Buses", 26, FontWeight.BOLD, ACCENT);
        Label sub     = lbl("Find buses by route. Leave both blank and click Search to see all.", 13, FontWeight.NORMAL, MUTED);

        // Source / Destination pickers
        ComboBox<String> srcBox = styledCombo("From City", 200);
        ComboBox<String> dstBox = styledCombo("To City",   200);
        srcBox.setEditable(true);
        dstBox.setEditable(true);
        srcBox.setItems(FXCollections.observableArrayList(busFleet.getAllSources()));
        dstBox.setItems(FXCollections.observableArrayList(busFleet.getAllDestinations()));

        Button searchBtn  = accentBtn("🔍  Search", ACCENT);
        Button showAllBtn = ghostBtn("Show All");

        HBox bar = new HBox(14, srcBox, dstBox, searchBtn, showAllBtn);
        bar.setAlignment(Pos.CENTER_LEFT);

        Label statusLbl = lbl("", 13, FontWeight.NORMAL, MUTED);

        // Results table
        searchTable = new TableView<>();
        searchTable.setStyle(tableCSS());
        searchTable.setPlaceholder(new Label("Use the search bar above."));
        VBox.setVgrow(searchTable, Priority.ALWAYS);

        searchTable.getColumns().addAll(
            col("Bus ID",    "busId",    90),
            col("Name",      "name",    175),
            col("Operator",  "operator",100),
            col("Route",     "route",   230),
            col("Departure", "departure",160),
            col("Fare ₹",    "fare",     80),
            col("Available", "available", 90),
            col("Status",    "status",   100)
        );
        searchTable.setItems(searchItems);

        // Populate with all buses on first open
        for (Bus b : busFleet.getBusList()) searchItems.add(new BusRow(b));

        searchBtn.setOnAction(e -> {
            String src = srcBox.getValue() == null ? "" : srcBox.getValue().trim();
            String dst = dstBox.getValue() == null ? "" : dstBox.getValue().trim();

            if (src.isEmpty() && dst.isEmpty()) {
                searchItems.clear();
                for (Bus b : busFleet.getBusList()) searchItems.add(new BusRow(b));
                statusLbl.setText(busFleet.getBusList().size() + " buses in fleet.");
                return;
            }
            if (src.isEmpty() || dst.isEmpty()) {
                statusLbl.setText("⚠  Enter both From and To, or leave both blank.");
                return;
            }
            List<Bus> results = busFleet.searchByRoute(src, dst);
            searchItems.clear();
            for (Bus b : results) searchItems.add(new BusRow(b));
            statusLbl.setText(results.isEmpty()
                ? "No buses found for " + src + " → " + dst + "."
                : results.size() + " bus(es) found.");
        });

        showAllBtn.setOnAction(e -> {
            searchItems.clear();
            for (Bus b : busFleet.getBusList()) searchItems.add(new BusRow(b));
            statusLbl.setText("Showing all " + busFleet.getBusList().size() + " buses.");
        });

        root.getChildren().addAll(heading, sub, bar, statusLbl, searchTable);
        return root;
    }

    // =========================================================================
    // TAB 3 — BOOK TICKET
    // =========================================================================
    private Node buildBooking() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:" + BG + ";-fx-border-color:transparent;");

        VBox root = new VBox(22);
        root.setPadding(new Insets(36));
        root.setStyle("-fx-background-color:" + BG + ";");

        Label heading = lbl("Book a Ticket", 26, FontWeight.BOLD, ACCENT);
        Label sub     = lbl("Select a bus and fill in passenger details to reserve your seat.", 13, FontWeight.NORMAL, MUTED);

        // ── Bus selector ──────────────────────────────────────────────────────
        Label busLbl = lbl("Select Bus", 14, FontWeight.BOLD, TEXT);
        bookBusCombo = new ComboBox<>();
        bookBusCombo.setPromptText("Choose a bus…");
        bookBusCombo.setStyle(comboCSS());
        bookBusCombo.setPrefWidth(580);
        refreshBusCombo();

        // ── Passenger form ────────────────────────────────────────────────────
        Label formTitle = lbl("Passenger Details", 18, FontWeight.BOLD, ACCENT2);

        TextField nameFld  = styledField("Full Name");
        TextField phoneFld = styledField("Phone Number");
        TextField emailFld = styledField("Email Address");
        TextField ageFld   = styledField("Age");

        GridPane form = new GridPane();
        form.setHgap(18);
        form.setVgap(14);
        form.setMaxWidth(680);
        addFormRow(form, 0, "Full Name",   nameFld);
        addFormRow(form, 1, "Phone",       phoneFld);
        addFormRow(form, 2, "Email",       emailFld);
        addFormRow(form, 3, "Age",         ageFld);

        Button bookBtn = accentBtn("🎫  Confirm Booking", ACCENT);
        bookBtn.setPrefWidth(220);

        Label resultLbl = lbl("", 15, FontWeight.BOLD,   SUCCESS);
        Label infoLbl   = lbl("", 13, FontWeight.NORMAL, MUTED);

        bookBtn.setOnAction(e -> {
            String combo = bookBusCombo.getValue();
            if (combo == null) { alert(Alert.AlertType.WARNING, "Please select a bus first."); return; }

            String busId = combo.split("\\|")[0].trim();
            Bus bus = busFleet.findById(busId);
            if (bus == null) { alert(Alert.AlertType.ERROR, "Bus not found."); return; }

            String name  = nameFld.getText().trim();
            String phone = phoneFld.getText().trim();
            String email = emailFld.getText().trim();
            String ageS  = ageFld.getText().trim();

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || ageS.isEmpty()) {
                alert(Alert.AlertType.WARNING, "All fields are required."); return;
            }
            int age;
            try { age = Integer.parseInt(ageS); }
            catch (NumberFormatException ex) { alert(Alert.AlertType.ERROR, "Age must be a number."); return; }

            bookBtn.setDisable(true);
            resultLbl.setText("⏳  Processing…");
            infoLbl.setText("");

            BookingThread bt = new BookingThread(bookingManager, bus, name, phone, email, age);
            bt.start();

            new Thread(() -> {
                try {
                    bt.join();
                    Booking result = bt.getResult();
                    Platform.runLater(() -> {
                        bookBtn.setDisable(false);
                        if (result == null) {
                            resultLbl.setStyle("-fx-text-fill:" + DANGER + ";");
                            resultLbl.setText("❌  Booking failed.");
                        } else if (result.getStatus() == BookingStatus.CONFIRMED) {
                            resultLbl.setStyle("-fx-text-fill:" + SUCCESS + ";");
                            resultLbl.setText("✅  Booking CONFIRMED!");
                            infoLbl.setText("Booking ID: " + result.getBookingId()
                                + "   Seat: " + result.getSeatNumber()
                                + " (" + result.getSeatType() + ")"
                                + "   Fare: Rs. " + (int) result.getFare());
                        } else {
                            resultLbl.setStyle("-fx-text-fill:" + WARNING + ";");
                            resultLbl.setText("⏳  Bus is FULL — added to WAITLIST.");
                            infoLbl.setText("Booking ID: " + result.getBookingId()
                                + "   You will be promoted when a seat opens.");
                        }
                        nameFld.clear(); phoneFld.clear(); emailFld.clear(); ageFld.clear();
                        refreshBusCombo();
                        rebuildDashStats();
                    });
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        });

        root.getChildren().addAll(
            heading, sub,
            busLbl, bookBusCombo,
            formTitle, form,
            bookBtn, resultLbl, infoLbl
        );
        scroll.setContent(root);
        return scroll;
    }

    // =========================================================================
    // TAB 4 — MY BOOKINGS
    // =========================================================================
    private Node buildMyBookings() {
        VBox root = new VBox(22);
        root.setPadding(new Insets(36));
        root.setStyle("-fx-background-color:" + BG + ";");

        Label heading = lbl("My Bookings", 26, FontWeight.BOLD, ACCENT);
        Label sub     = lbl("Select a booking and use Cancel to free the seat (waitlisted passengers are auto-promoted).", 13, FontWeight.NORMAL, MUTED);

        myBookingsTable = new TableView<>();
        myBookingsTable.setStyle(tableCSS());
        myBookingsTable.setPlaceholder(new Label("No bookings yet."));
        VBox.setVgrow(myBookingsTable, Priority.ALWAYS);

        myBookingsTable.getColumns().addAll(
            col("Booking ID", "bookingId",  100),
            col("Passenger",  "passenger",  140),
            col("Phone",      "phone",      110),
            col("Bus",        "busName",    165),
            col("Route",      "route",      220),
            col("Seat",       "seat",        60),
            col("Type",       "seatType",    75),
            col("Fare ₹",     "fare",        75),
            col("Status",     "status",     100),
            col("Booked At",  "bookedAt",   155)
        );
        myBookingsTable.setItems(bookingItems);
        refreshBookingTable();

        Button refreshBtn = ghostBtn("🔄  Refresh");
        Button cancelBtn  = accentBtn("❌  Cancel Selected", DANGER);
        Label  statusLbl  = lbl("", 13, FontWeight.BOLD, MUTED);

        refreshBtn.setOnAction(e -> {
            refreshBookingTable();
            statusLbl.setText("Refreshed — " + bookingItems.size() + " booking(s).");
        });

        cancelBtn.setOnAction(e -> {
            BookingRow sel = myBookingsTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                alert(Alert.AlertType.WARNING, "Please select a booking to cancel.");
                return;
            }
            if ("CANCELLED".equals(sel.getStatus())) {
                alert(Alert.AlertType.INFORMATION, "This booking is already cancelled.");
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Cancel booking " + sel.getBookingId() + "?\n\nThis cannot be undone.",
                ButtonType.YES, ButtonType.NO);
            confirm.setTitle("Confirm Cancellation");
            confirm.setHeaderText(null);
            confirm.showAndWait().ifPresent(btn -> {
                if (btn != ButtonType.YES) return;

                Bus bus = busFleet.findById(sel.getRawBusId());
                if (bus == null) {
                    alert(Alert.AlertType.ERROR, "Could not find bus — cancellation aborted.");
                    return;
                }

                CancellationThread ct = new CancellationThread(bookingManager, sel.getBookingId(), bus);
                ct.start();
                new Thread(() -> {
                    try {
                        ct.join();
                        waitlistNotifier.notifyWaitlist();   // wake waitlist thread
                        Platform.runLater(() -> {
                            if (ct.isSuccess()) {
                                statusLbl.setStyle("-fx-text-fill:" + SUCCESS + ";");
                                statusLbl.setText("✅  Booking " + sel.getBookingId() + " cancelled.");
                            } else {
                                statusLbl.setStyle("-fx-text-fill:" + DANGER + ";");
                                statusLbl.setText("❌  Cancellation failed.");
                            }
                            refreshBookingTable();
                            rebuildDashStats();
                        });
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            });
        });

        HBox actions = new HBox(14, refreshBtn, cancelBtn);
        root.getChildren().addAll(heading, sub, actions, statusLbl, myBookingsTable);
        return root;
    }

    // =========================================================================
    // TAB 5 — MANAGE BUSES
    // =========================================================================
    private Node buildManageBuses() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:" + BG + ";-fx-border-color:transparent;");

        VBox root = new VBox(26);
        root.setPadding(new Insets(36));
        root.setStyle("-fx-background-color:" + BG + ";");

        Label heading = lbl("Manage Buses", 26, FontWeight.BOLD, ACCENT);
        Label sub     = lbl("Admin panel — add or remove buses from the fleet.", 13, FontWeight.NORMAL, MUTED);

        // ── Add Bus ───────────────────────────────────────────────────────────
        Label addTitle = lbl("➕  Add New Bus", 18, FontWeight.BOLD, ACCENT2);

        TextField idFld   = styledField("Bus ID (e.g. BUS010)");
        TextField nmFld   = styledField("Bus Name");
        TextField opFld   = styledField("Operator");
        TextField seatFld = styledField("Total Seats");
        TextField fareFld = styledField("Base Fare (Rs.)");
        TextField srcFld  = styledField("From City");
        TextField dstFld  = styledField("To City");
        TextField distFld = styledField("Distance (km)");
        TextField hrsFld  = styledField("Estimated Hours");
        TextField depFld  = styledField("Departure  e.g. 2026-04-10T09:00");
        depFld.setPrefWidth(360);

        GridPane addForm = new GridPane();
        addForm.setHgap(18); addForm.setVgap(13); addForm.setMaxWidth(860);
        addFormRow(addForm, 0, "Bus ID",        idFld);
        addFormRow(addForm, 1, "Bus Name",      nmFld);
        addFormRow(addForm, 2, "Operator",      opFld);
        addFormRow(addForm, 3, "Total Seats",   seatFld);
        addFormRow(addForm, 4, "Base Fare",     fareFld);
        addFormRow(addForm, 5, "From City",     srcFld);
        addFormRow(addForm, 6, "To City",       dstFld);
        addFormRow(addForm, 7, "Distance (km)", distFld);
        addFormRow(addForm, 8, "Est. Hours",    hrsFld);
        addFormRow(addForm, 9, "Departure",     depFld);

        Button addBtn   = accentBtn("➕  Add Bus",    SUCCESS);
        Label  addMsgLbl = lbl("", 13, FontWeight.BOLD, SUCCESS);

        addBtn.setOnAction(e -> {
            try {
                String id   = idFld.getText().trim();
                String nm   = nmFld.getText().trim();
                String op   = opFld.getText().trim();
                int seats   = Integer.parseInt(seatFld.getText().trim());
                double fare = Double.parseDouble(fareFld.getText().trim());
                String src  = srcFld.getText().trim();
                String dst  = dstFld.getText().trim();
                double dist = Double.parseDouble(distFld.getText().trim());
                int hrs     = Integer.parseInt(hrsFld.getText().trim());
                LocalDateTime dep = LocalDateTime.parse(depFld.getText().trim(), DT_FMT);

                if (id.isEmpty() || nm.isEmpty() || src.isEmpty() || dst.isEmpty()) {
                    setMsg(addMsgLbl, "❌  All fields are required.", DANGER); return;
                }
                if (busFleet.findById(id) != null) {
                    setMsg(addMsgLbl, "❌  Bus ID already exists.", DANGER); return;
                }

                Route route = new Route("R" + id, src, dst, dist, hrs);
                Bus   bus   = new Bus(id, nm, seats, fare, route, dep, op);
                busFleet.addBus(bus);
                setMsg(addMsgLbl, "✅  Bus " + id + " — " + nm + " added!", SUCCESS);

                idFld.clear(); nmFld.clear(); opFld.clear(); seatFld.clear();
                fareFld.clear(); srcFld.clear(); dstFld.clear();
                distFld.clear(); hrsFld.clear(); depFld.clear();

                rebuildDashStats();
                refreshBusCombo();

            } catch (Exception ex) {
                setMsg(addMsgLbl, "❌  Invalid input: " + ex.getMessage(), DANGER);
            }
        });

        // ── Separator ─────────────────────────────────────────────────────────
        Separator sep1 = sep();

        // ── Remove Bus ────────────────────────────────────────────────────────
        Label removeTitle = lbl("🗑  Remove Bus", 18, FontWeight.BOLD, ACCENT2);
        TextField removeFld = styledField("Enter Bus ID to remove");
        removeFld.setPrefWidth(260);
        Button removeBtn  = accentBtn("Remove",  DANGER);
        Label  removeMsgLbl = lbl("", 13, FontWeight.BOLD, MUTED);

        removeBtn.setOnAction(e -> {
            String rid = removeFld.getText().trim();
            if (rid.isEmpty()) { alert(Alert.AlertType.WARNING, "Enter a Bus ID to remove."); return; }
            boolean ok = busFleet.removeBus(rid);
            setMsg(removeMsgLbl,
                ok ? "✅  Bus " + rid + " removed from fleet." : "❌  Bus ID not found.",
                ok ? SUCCESS : DANGER);
            removeFld.clear();
            rebuildDashStats();
            refreshBusCombo();
        });

        HBox removeBar = new HBox(12, removeFld, removeBtn);
        removeBar.setAlignment(Pos.CENTER_LEFT);

        // ── Separator ─────────────────────────────────────────────────────────
        Separator sep2 = sep();

        // ── Export Report ─────────────────────────────────────────────────────
        Label exportTitle = lbl("📄  Export Report", 18, FontWeight.BOLD, ACCENT2);
        Label exportSub   = lbl("Exports a full booking_report.txt to the project folder.", 13, FontWeight.NORMAL, MUTED);
        Button exportBtn  = ghostBtn("📄  Export Booking Report");
        Label  exportMsg  = lbl("", 13, FontWeight.NORMAL, MUTED);

        exportBtn.setOnAction(e -> {
            FileHandler.exportReport(bookingManager);
            exportMsg.setText("✅  booking_report.txt written to project folder.");
        });

        root.getChildren().addAll(
            heading, sub,
            addTitle, addForm, addBtn, addMsgLbl,
            sep1,
            removeTitle, removeBar, removeMsgLbl,
            sep2,
            exportTitle, exportSub, exportBtn, exportMsg
        );
        scroll.setContent(root);
        return scroll;
    }

    // =========================================================================
    // INTERNAL REFRESH HELPERS
    // =========================================================================
    private void refreshBookingTable() {
        bookingItems.clear();
        for (Booking b : bookingManager.getAllBookings())
            bookingItems.add(new BookingRow(b));
    }

    private void refreshBusCombo() {
        if (bookBusCombo == null) return;
        bookBusCombo.getItems().clear();
        for (Bus b : busFleet.getBusList()) {
            bookBusCombo.getItems().add(
                b.getVehicleId()
                + " | " + b.getVehicleName()
                + " | " + b.getRoute().getSource() + " → " + b.getRoute().getDestination()
                + " | Avail: " + b.getAvailableSeats()
                + " | Rs." + (int) b.getBaseFare()
            );
        }
    }

    // =========================================================================
    // UI FACTORY HELPERS
    // =========================================================================

    private Tab makeTab(String title, Node content) {
        Tab tab = new Tab(title, content);
        tab.setStyle("-fx-background-color:" + CARD2 + ";-fx-text-fill:" + TEXT + ";");
        return tab;
    }

    private VBox statCard(String labelText, String value, String color, String icon) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(18, 22, 18, 22));
        card.setMinWidth(202);
        card.setStyle(
            "-fx-background-color:" + CARD + ";"
            + "-fx-background-radius:12;"
            + "-fx-border-color:" + color + "44;"
            + "-fx-border-radius:12;"
            + "-fx-border-width:1.5;"
        );
        Label top = lbl(icon + "  " + labelText, 13, FontWeight.NORMAL, MUTED);
        Label val = lbl(value, 28, FontWeight.BOLD, color);
        card.getChildren().addAll(top, val);
        return card;
    }

    @SuppressWarnings("unchecked")
    private <T> TableColumn<T, String> col(String header, String prop, int w) {
        TableColumn<T, String> c = new TableColumn<>(header);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }

    private Label lbl(String text, int size, FontWeight weight, String color) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", weight, size));
        l.setStyle("-fx-text-fill:" + color + ";");
        return l;
    }

    private TextField styledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefWidth(290);
        String base = "-fx-background-color:" + INPUT_BG + ";"
            + "-fx-text-fill:" + TEXT + ";"
            + "-fx-prompt-text-fill:" + MUTED + ";"
            + "-fx-background-radius:8;"
            + "-fx-padding:8 12;";
        tf.setStyle(base + "-fx-border-color:" + ACCENT + "55;-fx-border-radius:8;");
        tf.focusedProperty().addListener((obs, old, focused) ->
            tf.setStyle(base + (focused
                ? "-fx-border-color:" + ACCENT + ";-fx-border-radius:8;"
                : "-fx-border-color:" + ACCENT + "55;-fx-border-radius:8;"))
        );
        return tf;
    }

    private ComboBox<String> styledCombo(String prompt, int width) {
        ComboBox<String> cb = new ComboBox<>();
        cb.setPromptText(prompt);
        cb.setPrefWidth(width);
        cb.setStyle(comboCSS());
        return cb;
    }

    private Button accentBtn(String text, String color) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        String on  = "-fx-background-color:" + color + ";-fx-text-fill:white;"
            + "-fx-background-radius:8;-fx-padding:10 22;-fx-cursor:hand;";
        String off = "-fx-background-color:" + color + "cc;-fx-text-fill:white;"
            + "-fx-background-radius:8;-fx-padding:10 22;-fx-cursor:hand;";
        btn.setStyle(on);
        btn.setOnMouseEntered(e -> btn.setStyle(off));
        btn.setOnMouseExited(e  -> btn.setStyle(on));
        return btn;
    }

    private Button ghostBtn(String text) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));
        btn.setStyle(
            "-fx-background-color:transparent;"
            + "-fx-text-fill:" + ACCENT2 + ";"
            + "-fx-border-color:" + ACCENT2 + ";"
            + "-fx-border-radius:8;-fx-background-radius:8;"
            + "-fx-padding:10 22;-fx-cursor:hand;"
        );
        return btn;
    }

    private void addFormRow(GridPane grid, int row, String labelText, TextField field) {
        Label lbl = lbl(labelText, 13, FontWeight.NORMAL, MUTED);
        GridPane.setConstraints(lbl,   0, row);
        GridPane.setConstraints(field, 1, row);
        grid.getChildren().addAll(lbl, field);
    }

    private Separator sep() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color:" + ACCENT + "33;");
        VBox.setMargin(s, new Insets(6, 0, 6, 0));
        return s;
    }

    private String tableCSS() {
        return "-fx-background-color:" + CARD + ";"
            + "-fx-control-inner-background:" + CARD + ";"
            + "-fx-table-cell-border-color:transparent;"
            + "-fx-border-color:" + ACCENT + "33;"
            + "-fx-border-radius:8;";
    }

    private String comboCSS() {
        return "-fx-background-color:" + INPUT_BG + ";"
            + "-fx-text-fill:" + TEXT + ";"
            + "-fx-prompt-text-fill:" + MUTED + ";"
            + "-fx-background-radius:8;"
            + "-fx-border-color:" + ACCENT + "55;"
            + "-fx-border-radius:8;"
            + "-fx-padding:4 8;";
    }

    private void alert(Alert.AlertType type, String msg) {
        Alert a = new Alert(type, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void setMsg(Label lbl, String text, String color) {
        lbl.setText(text);
        lbl.setStyle("-fx-text-fill:" + color + ";-fx-font-family:'Segoe UI';-fx-font-size:13;");
    }

    // =========================================================================
    public static void main(String[] args) {
        launch(args);
    }
}
