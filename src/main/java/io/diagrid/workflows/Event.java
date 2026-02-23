package io.diagrid.workflows;

public class Event {

  private String id;
  private String message;
  private String eventType;

  public Event() {
  }

  public Event(String id, String message, String eventType) {
    this.id = id;
    this.message = message;
    this.eventType = eventType;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public String getEventType() {
    return eventType;
  }

  public void setEventType(String eventType) {
    this.eventType = eventType;
  }

  @Override
  public String toString() {
    return "Event{id='" + id + "', eventType='" + eventType + "', message='" + message + "'}";
  }
}