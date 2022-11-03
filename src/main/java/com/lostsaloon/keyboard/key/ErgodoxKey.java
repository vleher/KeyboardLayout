package com.lostsaloon.keyboard.key;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ErgodoxKey {
  private final Logger logger = LogManager.getLogger();

  private String primaryKey;
  private String secondaryKey;
  private Integer row;
  private Integer column;
  private Integer finger;
  private Integer hand;
  private Integer difficulty;
  private Boolean enabled;

  public Integer getColumn() {
    return column;
  }

  public void setColumn(Integer column) {
    this.column = column;
  }

  public Integer getDifficulty() {
    return difficulty;
  }

  public void setDifficulty(Integer difficulty) {
    this.difficulty = difficulty;
  }

  public Boolean getEnabled() {
    return enabled;
  }

  public void setEnabled(Boolean enabled) {
    this.enabled = enabled;
  }

  public Integer getFinger() {
    return finger;
  }

  public void setFinger(Integer finger) {
    this.finger = finger;
  }

  public Integer getHand() {
    return hand;
  }

  public void setHand(Integer hand) {
    this.hand = hand;
  }

  public String getPrimaryKey() {
    return primaryKey;
  }

  public void setPrimaryKey(String primaryKey) {
    this.primaryKey = primaryKey;
  }

  public Integer getRow() {
    return row;
  }

  public void setRow(Integer row) {
    this.row = row;
  }

  public String getSecondaryKey() {
    return secondaryKey;
  }

  public void setSecondaryKey(String secondaryKey) {
    this.secondaryKey = secondaryKey;
  }

  @Override
  public String toString() {
    return "" + (primaryKey == null ? " " : primaryKey) + (secondaryKey == null ? " " : secondaryKey) + " [" + hand + "/" + finger
        + "/" + row + "/" + difficulty + "]";
  }
}
