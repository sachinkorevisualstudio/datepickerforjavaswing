package modernuiforjavaswing;

import java.awt.Image;
import java.beans.*;

public class DateTimePickerBeanInfo extends SimpleBeanInfo {
    
    private final static Class beanClass = DateTimePicker.class;
    private Image icon;
    
    public DateTimePickerBeanInfo() {
        // Load the icon in the constructor instead of static block
        icon = loadImage("DateTimePickerIcon.png");
    }
    
    @Override
    public Image getIcon(int iconKind) {
        if (icon != null) {
            return icon;
        }
        return super.getIcon(iconKind);
    }
    
    public PropertyDescriptor[] getPropertyDescriptors() {
        try {
            PropertyDescriptor value = new PropertyDescriptor("value", DateTimePicker.class);
            PropertyDescriptor minDate = new PropertyDescriptor("minDate", DateTimePicker.class);
            PropertyDescriptor maxDate = new PropertyDescriptor("maxDate", DateTimePicker.class);
            PropertyDescriptor format = new PropertyDescriptor("format", DateTimePicker.class);
            PropertyDescriptor customFormat = new PropertyDescriptor("customFormat", DateTimePicker.class);
            PropertyDescriptor showUpDown = new PropertyDescriptor("showUpDown", DateTimePicker.class);
            PropertyDescriptor showCheckBox = new PropertyDescriptor("showCheckBox", DateTimePicker.class);
            PropertyDescriptor checked = new PropertyDescriptor("checked", DateTimePicker.class);
            PropertyDescriptor rightToLeft = new PropertyDescriptor("rightToLeft", DateTimePicker.class);
            PropertyDescriptor calendarTitleColor = new PropertyDescriptor("calendarTitleColor", DateTimePicker.class);
            PropertyDescriptor calendarTrailingForeColor = new PropertyDescriptor("calendarTrailingForeColor", DateTimePicker.class);
            
            return new PropertyDescriptor[] {
                value, minDate, maxDate, format, customFormat, 
                showUpDown, showCheckBox, checked, rightToLeft,
                calendarTitleColor, calendarTrailingForeColor
            };
        } catch (IntrospectionException e) {
            return null;
        }
    }
}