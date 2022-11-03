package com.lostsaloon.keyboard.impl;

public class HalmakKeyboard extends GenericKeyboard {
  final char[][] layout = new char[][]{
      {'s', 'S', 'h', 'H', 'n', 'N', 't', 'T', ',', '<', ' ', ' ', '\'', '"', '.', '>', 'a', 'A', 'e', 'E', 'o', 'O', 'i', 'I'},
      {'w', 'W', 'l', 'L', 'r', 'R', 'b', 'B', 'z', 'Z', '[', '{', ']', '}', '\\', '|', 'q', 'Q', 'u', 'U', 'd', 'D', 'j', 'J'},
      {'f', 'F', 'm', 'M', 'v', 'V', 'c', 'C', '/', '?', ' ', ' ', ' ', ' ', 'y', 'Y', 'g', 'G', 'p', 'P', 'x', 'X', 'k', 'K'},
      {'1', '!', '2', '@', '3', '#', '4', '$', '5', '%', '[', '{', ']', '}', '6', '^', '7', '&', '8', '*', '9', '(', '0', ')'}};

  public HalmakKeyboard() {
    super("Hal");
    initializeLayout(layout);
  }
}
