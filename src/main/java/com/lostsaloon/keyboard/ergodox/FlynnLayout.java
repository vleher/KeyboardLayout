package com.lostsaloon.keyboard.ergodox;

public class FlynnLayout extends ErgodoxEZ {

  final String row0 = "  1!2@3#4$5%    6^7&8*9 0   ";
  final String row1 = "`~qQoOrRfFxX  -_zZyYmMbBkK\\|";
  final String row2 = "[{iIaAnNsSgG    jJeEhHtTcC]}";
  final String row3 = "( uU.>lLdD=+    /?,<vVwWpP) ";
  final String row4 = "    ;:                 '\"   ";

  public FlynnLayout() {
    super("Flyn");
    assignKeyValues(row0 + row1 + row2 + row3 + row4);
  }
}
