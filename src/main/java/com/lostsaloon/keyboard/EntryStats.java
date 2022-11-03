package com.lostsaloon.keyboard;

public class EntryStats {
  private Double difficulty;
  private Double cost;
  private boolean sameRow;
  private Double handUsage;
  private Integer count;

  public Double getCost() {
    return cost;
  }

  public void setCost(Double cost) {
    this.cost = cost;
  }

  public Integer getCount() {
    return count;
  }

  public void setCount(Integer count) {
    this.count = count;
  }

  public Double getDifficulty() {
    return difficulty;
  }

  public void setDifficulty(Double difficulty) {
    this.difficulty = difficulty;
  }

  public Double getHandUsage() {
    return handUsage;
  }

  public void setHandUsage(Double handUsage) {
    this.handUsage = handUsage;
  }

  public boolean isSameRow() {
    return sameRow;
  }

  public void setSameRow(boolean sameRow) {
    this.sameRow = sameRow;
  }

  @Override
  public String toString() {
    return "{" + "difficulty=" + difficulty + ", cost=" + cost + ", sameRow=" + sameRow + ", handUsage=" + handUsage
        + ", count=" + count + '}';
  }
}
