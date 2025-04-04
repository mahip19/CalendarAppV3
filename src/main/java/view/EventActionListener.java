package view;

import java.time.LocalDate;
import java.util.Map;

public interface EventActionListener {
  void onAddEvent(LocalDate date, Map<String,Object> eventDetails);
}
