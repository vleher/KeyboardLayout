package com.lostsaloon.keyboard.impl;

public class My2Keyboard extends GenericKeyboard {

  final char[][] myLayout = new char[][]{
      {'c', 'C', 'i', 'I', 'e', 'E', 'a', 'A', ';', ':', '-', '_', '`', '~', '.', '>', 'h', 'H', 't', 'T', 's', 'S', 'n', 'N'},
      {'x', 'X', 'y', 'Y', 'o', 'O', 'u', 'U', ',', '<', 'q', 'Q', 'z', 'Z', '\'', '"', 'l', 'L', 'd', 'D', 'w', 'W', 'j', 'J'},
      {'b', 'B', 'm', 'M', 'k', 'K', 'g', 'G', '=', '+', ' ', ' ', '\\', '|', '/', '?', 'r', 'R', 'v', 'V', 'f', 'F', 'p', 'P'},
      {'1', '!', '2', '@', '3', '#', '4', '$', '5', '%', '[', '{', ']', '}', '6', '^', '7', '&', '8', '*', '9', '(', '0', ')'}};

  public My2Keyboard() {
    super("MyTwo");
    initializeLayout(myLayout);
  }
}
