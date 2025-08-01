package modernuiforjavaswing;

import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;
import javax.swing.*;
import javax.swing.border.*;

public class DateTimePicker extends JPanel implements java.io.Serializable {
    public enum Format {
        LONG, SHORT, TIME, CUSTOM
    }

    // Properties
    private LocalDateTime value = LocalDateTime.now();
    private LocalDate minDate = LocalDate.MIN;
    private LocalDate maxDate = LocalDate.MAX;
    private Format format = Format.SHORT;
    private String customFormat = "dd-MM-yyyy";
    private boolean showUpDown = false;
    private boolean showCheckBox = false;
    private boolean checked = true;
    private boolean rightToLeft = false;
    private Color calendarTitleColor = new Color(0, 120, 215);
    private Color selectedDateColor = new Color(0, 120, 215);
    private Color trailingDateColor = new Color(180, 180, 180);
    private Color todayColor = new Color(255, 255, 0);

    // UI Components
    private JFormattedTextField textField;
    private JButton dropDownButton;
    private JCheckBox checkBox;
    private JPanel calendarPanel;
    private JPanel monthYearPanel;
    private JComboBox<String> monthCombo;
    private JComboBox<Integer> yearCombo;
    private JPanel dayNamesPanel;
    private JPanel daysPanel;
    private JButton todayButton;
    private JButton closeButton;

    private YearMonth currentYearMonth;
    private JDialog popup;
    private DateTimeFormatter formatter;

    public DateTimePicker() {
        try {
            initComponents();
            updateDisplay();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize DateTimePicker: " + e.getMessage(), e);
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));
        
        // Initialize checkbox if needed
        checkBox = new JCheckBox();
        checkBox.setSelected(checked);
        checkBox.addItemListener(e -> {
            boolean newChecked = checkBox.isSelected();
            this.checked = newChecked;
            setEnabled(newChecked);
            firePropertyChange("checked", !newChecked, newChecked);
        });
        
        // Create formatter based on current format
        updateFormatter();
        
        // Main text field
        textField = new JFormattedTextField();
        textField.setColumns(10);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC)),
            BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Add focus listener to handle text editing
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                parseTextInput();
            }
        });
        
        // Add key listener for navigation
        textField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_ENTER:
                        parseTextInput();
                        break;
                    case KeyEvent.VK_UP:
                        incrementDay(1);
                        break;
                    case KeyEvent.VK_DOWN:
                        incrementDay(-1);
                        break;
                }
            }
            
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                }
            }
        });

        // Dropdown button
        dropDownButton = new JButton("▼");
        dropDownButton.setMargin(new Insets(0, 2, 0, 2));
        dropDownButton.setBorder(BorderFactory.createLineBorder(new Color(0xCCCCCC)));
        dropDownButton.setBackground(new Color(0xF0F0F0));
        dropDownButton.setFocusPainted(false);
        dropDownButton.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        dropDownButton.addActionListener(e -> toggleCalendar());
        
        // Layout components
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(textField, BorderLayout.CENTER);
        mainPanel.add(dropDownButton, BorderLayout.EAST);
        
        if (showCheckBox) {
            JPanel container = new JPanel(new BorderLayout());
            container.add(checkBox, BorderLayout.WEST);
            container.add(mainPanel, BorderLayout.CENTER);
            add(container, BorderLayout.CENTER);
        } else {
            add(mainPanel, BorderLayout.CENTER);
        }
        
        // Create calendar popup
        createCalendarPopup();
    }

    private void updateDisplay() {
        textField.setText(value.format(formatter));
        if (checkBox != null) {
            checkBox.setVisible(showCheckBox);
        }
        
        // Use HTML-encoded emoji with fallback support
        if (showUpDown) {
            dropDownButton.setText("▲");
        } else {
            try {
                // Try HTML rendering first
                dropDownButton.setText("<html>&#128197;</html>"); // 📅
                
                // Verify if the emoji rendered correctly
                if (dropDownButton.getText().contains("&#128197;")) {
                    // Fallback to Unicode if HTML failed
                    dropDownButton.setText("📅");
                    
                    // Final fallback to text if Unicode fails
                    if (dropDownButton.getText().isEmpty() || dropDownButton.getText().equals("?")) {
                        dropDownButton.setText("Cal");
                    }
                }
            } catch (Exception e) {
                // Ultimate fallback
                dropDownButton.setText("▼");
            }
        }
        
        // Ensure proper font support
        dropDownButton.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
    }

    private void incrementDay(int amount) {
        setValue(value.plusDays(amount));
    }

    private void updateFormatter() {
        switch (format) {
            case LONG:
                formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
                break;
            case SHORT:
                formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                break;
            case TIME:
                formatter = DateTimeFormatter.ofPattern("hh:mm a");
                break;
            case CUSTOM:
                formatter = DateTimeFormatter.ofPattern(customFormat);
                break;
            default:
                formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        }
    }

    private void parseTextInput() {
        try {
            LocalDate newDate = LocalDate.parse(textField.getText(), formatter);
            if (!newDate.equals(value.toLocalDate())) {
                value = LocalDateTime.of(newDate, value.toLocalTime());
                firePropertyChange("value", null, value);
            }
        } catch (DateTimeException e) {
            updateDisplay();
        }
    }

    private void createCalendarPopup() {
        popup = new JDialog((Frame)null, "", true);
        popup.setUndecorated(true);
        popup.getContentPane().setBackground(Color.WHITE);
        popup.getContentPane().setLayout(new BorderLayout());
        
        popup.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                popup.setVisible(false);
            }
        });
     
        // Main calendar panel
        calendarPanel = new JPanel(new BorderLayout(0, 0));
        calendarPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x999999)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        // Create header panel with close button
        JPanel headerClosePanel = new JPanel(new BorderLayout());
        
        // Close button
        closeButton = new JButton("× Esc");
        closeButton.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setFont(new Font("Arial", Font.BOLD, 14));
        closeButton.setForeground(Color.GRAY);
        closeButton.addActionListener(e -> popup.setVisible(false));
        
        headerClosePanel.add(closeButton, BorderLayout.EAST);
        
        // Month/Year selection panel
        monthYearPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        monthYearPanel.setBackground(calendarTitleColor);
        
        // Navigation buttons
        JButton prevMonth = new JButton("<");
        prevMonth.addActionListener(e -> navigateMonth(-1));
        prevMonth.setMargin(new Insets(0, 2, 0, 2));
        prevMonth.setFocusPainted(false);
        
        JButton nextMonth = new JButton(">");
        nextMonth.addActionListener(e -> navigateMonth(1));
        nextMonth.setMargin(new Insets(0, 2, 0, 2));
        nextMonth.setFocusPainted(false);
        
        // Month combo box
        monthCombo = new JComboBox<>(new String[]{"January", "February", "March", "April", 
            "May", "June", "July", "August", "September", "October", "November", "December"});
        monthCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        monthCombo.addActionListener(e -> updateMonthYearSelection());
        
        // Year combo box
        yearCombo = new JComboBox<>();
        yearCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        yearCombo.addActionListener(e -> updateMonthYearSelection());
        
        monthYearPanel.add(prevMonth);
        monthYearPanel.add(monthCombo);
        monthYearPanel.add(yearCombo);
        monthYearPanel.add(nextMonth);
        
        // Day names panel
        dayNamesPanel = new JPanel(new GridLayout(1, 7, 0, 0));
        String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : dayNames) {
            JLabel label = new JLabel(day, JLabel.CENTER);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            label.setForeground(new Color(0x666666));
            dayNamesPanel.add(label);
        }
        
        // Days panel
        daysPanel = new JPanel(new GridLayout(6, 7, 0, 0)) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(250, 150);
            }
        };
        daysPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        
        // Today button panel
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        todayButton = new JButton("Today");
        todayButton.addActionListener(e -> {
            setValue(LocalDateTime.now());
            popup.setVisible(false);
        });
        footerPanel.add(todayButton);
        
        // Assemble calendar with close button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(headerClosePanel, BorderLayout.NORTH);
        headerPanel.add(monthYearPanel, BorderLayout.CENTER);
        headerPanel.add(dayNamesPanel, BorderLayout.SOUTH);
        
        calendarPanel.add(headerPanel, BorderLayout.NORTH);
        calendarPanel.add(daysPanel, BorderLayout.CENTER);
        calendarPanel.add(footerPanel, BorderLayout.SOUTH);
        
        popup.getContentPane().add(calendarPanel);
        popup.pack();
        
        // Add key listener to the root pane for Escape key
        popup.getRootPane().registerKeyboardAction(
            e -> popup.setVisible(false),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void navigateMonth(int months) {
        currentYearMonth = currentYearMonth.plusMonths(months);
        monthCombo.setSelectedIndex(currentYearMonth.getMonthValue() - 1);
        yearCombo.setSelectedItem(currentYearMonth.getYear());
        updateCalendar();
    }

    private void updateMonthYearSelection() {
        if (monthCombo.getSelectedIndex() >= 0 && yearCombo.getSelectedItem() != null) {
            int year = (Integer)yearCombo.getSelectedItem();
            int month = monthCombo.getSelectedIndex() + 1;
            currentYearMonth = YearMonth.of(year, month);
            updateCalendar();
        }
    }

    private void toggleCalendar() {
        if (popup.isVisible()) {
            popup.setVisible(false);
        } else {
            showCalendarPopup();
        }
    }

    private void showCalendarPopup() {
        // Initialize with current date if value is null or use existing value
        if (value == null) {
            value = LocalDateTime.now();
        }
        
        // Set current year month based on the value
        currentYearMonth = YearMonth.from(value);
        
        // Update month combo
        monthCombo.setSelectedIndex(currentYearMonth.getMonthValue() - 1);
        
        // Update year combo
        yearCombo.removeAllItems();
        int currentYear = Year.now().getValue();
        int selectedYear = currentYearMonth.getYear();
        
        // Make sure our selected year is in the range
        int startYear = Math.min(selectedYear, currentYear) - 10;
        int endYear = Math.max(selectedYear, currentYear) + 10;
        
        for (int year = startYear; year <= endYear; year++) {
            yearCombo.addItem(year);
        }
        
        // Set selected year - this must be done AFTER populating the combo box
        yearCombo.setSelectedItem(selectedYear);
        
        updateCalendar();
        
        Point loc = textField.getLocationOnScreen();
        popup.setLocation(loc.x, loc.y + textField.getHeight());
        popup.setVisible(true);
    }

    private void updateCalendar() {
        daysPanel.removeAll();
        
        LocalDate firstOfMonth = currentYearMonth.atDay(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7;
        LocalDate today = LocalDate.now();
        
        // Add empty cells for days before the first of the month
        for (int i = 0; i < dayOfWeek; i++) {
            daysPanel.add(createEmptyDayLabel());
        }
        
        // Add day buttons
        for (int day = 1; day <= currentYearMonth.lengthOfMonth(); day++) {
            LocalDate date = currentYearMonth.atDay(day);
            JButton dayButton = createDayButton(day, date, today);
            
            // Highlight today's date
            if (date.equals(today)) {
                dayButton.setBorder(BorderFactory.createLineBorder(todayColor));
                dayButton.setFont(dayButton.getFont().deriveFont(Font.BOLD));
            }
            
            // Highlight selected date
            if (date.equals(value.toLocalDate())) {
                dayButton.setForeground(Color.WHITE);
                dayButton.setBackground(selectedDateColor);
                dayButton.setOpaque(true);
            }
            
            daysPanel.add(dayButton);
        }
        
        // Fill remaining cells
        int totalCells = 6 * 7;
        int daysAdded = dayOfWeek + currentYearMonth.lengthOfMonth();
        int remainingCells = totalCells - daysAdded;
        
        for (int i = 0; i < remainingCells; i++) {
            daysPanel.add(createEmptyDayLabel());
        }
        
        daysPanel.revalidate();
        daysPanel.repaint();
    }

    private JLabel createEmptyDayLabel() {
        JLabel label = new JLabel("", JLabel.CENTER);
        label.setPreferredSize(new Dimension(30, 20));
        return label;
    }

    private JButton createDayButton(int day, LocalDate date, LocalDate today) {
        JButton dayButton = new JButton(String.valueOf(day));
        dayButton.setMargin(new Insets(0, 0, 0, 0));
        dayButton.setBorder(BorderFactory.createEmptyBorder());
        dayButton.setContentAreaFilled(false);
        dayButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dayButton.setFocusPainted(false);
        dayButton.setPreferredSize(new Dimension(30, 20));
        
        if (date.isBefore(minDate) || date.isAfter(maxDate)) {
            dayButton.setEnabled(false);
            dayButton.setForeground(Color.LIGHT_GRAY);
        } else if (date.getMonth() != currentYearMonth.getMonth()) {
            dayButton.setForeground(trailingDateColor);
        }
        
        dayButton.addActionListener(e -> {
            value = LocalDateTime.of(date, value.toLocalTime());
            updateDisplay();
            popup.setVisible(false);
            firePropertyChange("value", null, value);
        });
        
        return dayButton;
    }

    // Property accessors
    public LocalDateTime getValue() { return value; }
    public void setValue(LocalDateTime value) { 
        LocalDateTime old = this.value;
        this.value = value != null ? value : LocalDateTime.now(); // Ensure never null
        
        // Update the calendar display if popup is visible
        if (popup != null && popup.isVisible()) {
            showCalendarPopup();
        }
        
        updateDisplay();
        firePropertyChange("value", old, this.value);
    }

    public LocalDate getMinDate() { return minDate; }
    public void setMinDate(LocalDate minDate) { 
        this.minDate = minDate;
        firePropertyChange("minDate", null, minDate);
    }

    public LocalDate getMaxDate() { return maxDate; }
    public void setMaxDate(LocalDate maxDate) { 
        this.maxDate = maxDate;
        firePropertyChange("maxDate", null, maxDate);
    }

    public Format getFormat() { return format; }
    public void setFormat(Format format) { 
        this.format = format;
        updateFormatter();
        updateDisplay();
        firePropertyChange("format", null, format);
    }

    public String getCustomFormat() { return customFormat; }
    public void setCustomFormat(String customFormat) { 
        this.customFormat = customFormat;
        updateFormatter();
        updateDisplay();
        firePropertyChange("customFormat", null, customFormat);
    }

    public boolean isShowUpDown() { return showUpDown; }
    public void setShowUpDown(boolean showUpDown) { 
        this.showUpDown = showUpDown;
        updateDisplay();
        firePropertyChange("showUpDown", !showUpDown, showUpDown);
    }

    public boolean isShowCheckBox() { return showCheckBox; }
    public void setShowCheckBox(boolean showCheckBox) { 
        this.showCheckBox = showCheckBox;
        updateDisplay();
        firePropertyChange("showCheckBox", !showCheckBox, showCheckBox);
    }

    public boolean isChecked() { return checked; }
    public void setChecked(boolean checked) { 
        boolean old = this.checked;
        this.checked = checked;
        if (checkBox != null) {
            checkBox.setSelected(checked);
        }
        setEnabled(checked);
        firePropertyChange("checked", old, checked);
    }

    public boolean isRightToLeft() { return rightToLeft; }
    public void setRightToLeft(boolean rightToLeft) { 
        this.rightToLeft = rightToLeft;
        applyRightToLeft();
        firePropertyChange("rightToLeft", !rightToLeft, rightToLeft);
    }

    public Color getCalendarTitleColor() { return calendarTitleColor; }
    public void setCalendarTitleColor(Color calendarTitleColor) { 
        this.calendarTitleColor = calendarTitleColor;
        updateCalendarColors();
        firePropertyChange("calendarTitleColor", null, calendarTitleColor);
    }

    public Color getCalendarTrailingForeColor() { return trailingDateColor; }
    public void setCalendarTrailingForeColor(Color calendarTrailingForeColor) { 
        this.trailingDateColor = calendarTrailingForeColor;
        updateCalendarColors();
        firePropertyChange("calendarTrailingForeColor", null, calendarTrailingForeColor);
    }

    public Color getSelectedDateColor() { return selectedDateColor; }
    public void setSelectedDateColor(Color selectedDateColor) { 
        this.selectedDateColor = selectedDateColor;
        updateCalendarColors();
        firePropertyChange("selectedDateColor", null, selectedDateColor);
    }

    private void applyRightToLeft() {
        ComponentOrientation orientation = rightToLeft ? 
            ComponentOrientation.RIGHT_TO_LEFT : 
            ComponentOrientation.LEFT_TO_RIGHT;
        
        this.setComponentOrientation(orientation);
        textField.setComponentOrientation(orientation);
        if (popup != null) {
            popup.setComponentOrientation(orientation);
        }
    }

    private void updateCalendarColors() {
        if (monthYearPanel != null) {
            monthYearPanel.setBackground(calendarTitleColor);
        }
        if (popup != null && popup.isVisible()) {
            updateCalendar();
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        textField.setEnabled(enabled);
        dropDownButton.setEnabled(enabled);
        if (checkBox != null) {
            checkBox.setEnabled(true);
        }
    }
}