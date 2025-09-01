package com.lostsaloon.keyboard.key;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.lostsaloon.keyboard.Key;

public class GenericKey implements Key {
    private final Logger logger = LogManager.getLogger();

    private String primaryKey;
    private String secondaryKey;
    private Integer row;
    private Integer column;
    private Integer finger;
    private Integer hand;

    private Integer leftCount = 0;
    private Integer rightCount = 0;
    private Integer[] rowsCount = new Integer[4];
    private Integer[] colsCount = new Integer[12];

    public GenericKey(final String primaryKey, final String secondaryKey) {
        this.primaryKey = primaryKey;
        this.secondaryKey = secondaryKey;
    }

    public GenericKey(final String primaryKey) {
        this.primaryKey = primaryKey;
    }

    public GenericKey(final Integer row, final Integer column) {
        this.row = row;
        this.column = column;
        assignFinger(column);
        assignHand(column);
    }

    private void assignFinger(final Integer column) {
        switch (column) {
            case 3:
            case 8:
                finger = 1;
                break;
            case 2:
            case 9:
                finger = 0;
                break;
            case 1:
            case 10:
                finger = 2;
                break;
            case 0:
            case 11:
                finger = 3;
                break;
            case 4:
            case 7:
                finger = 4;
                break;
            case 5:
            case 6:
                finger = 5;
                break;
        }
    }

    private void assignHand(final Integer column) {
        if (column > 5) {
            hand = 1;
        } else {
            hand = 0;
        }

        logger.debug("Assigning hand: {} :{}", column, this);
    }

    public Integer[] getColsCount() {
        return colsCount;
    }

    public void setColsCount(final Integer[] colsCount) {
        this.colsCount = colsCount;
    }

    public Integer getColumn() {
        return column;
    }

    public void setColumn(final Integer column) {
        this.column = column;
    }

    public Integer getFinger() {
        return finger;
    }

    public void setFinger(final Integer finger) {
        this.finger = finger;
    }

    public Integer getHand() {
        return hand;
    }

    public void setHand(final Integer hand) {
        this.hand = hand;
    }

    public Integer getLeftCount() {
        return leftCount;
    }

    public void setLeftCount(final Integer leftCount) {
        this.leftCount = leftCount;
    }

    public Logger getLogger() {
        return logger;
    }

    public String getPrimaryKey() {
        return primaryKey;
    }

    public void setPrimaryKey(final String primaryKey) {
        this.primaryKey = primaryKey;
    }

    public Integer getPriority() {
        return finger + (row * 2);
    }

    public Integer getRightCount() {
        return rightCount;
    }

    public void setRightCount(final Integer rightCount) {
        this.rightCount = rightCount;
    }

    public Integer getRow() {
        return row;
    }

    public void setRow(final Integer row) {
        this.row = row;
    }

    public Integer[] getRowsCount() {
        return rowsCount;
    }

    public void setRowsCount(final Integer[] rowsCount) {
        this.rowsCount = rowsCount;
    }

    public String getSecondaryKey() {
        return secondaryKey;
    }

    public void setSecondaryKey(final String secondaryKey) {
        this.secondaryKey = secondaryKey;
    }

    @Override
    public String toString() {
        return "" + (primaryKey == null ? " " : primaryKey) + (secondaryKey == null ? " " : secondaryKey) + " [H:"
                + hand + "/F:" + finger + "/R:" + row + "]";
    }
}
