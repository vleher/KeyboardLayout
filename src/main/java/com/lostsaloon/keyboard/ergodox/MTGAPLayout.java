package com.lostsaloon.keyboard.ergodox;

public class MTGAPLayout extends ErgodoxEZ {

  final String row0 = "  1!2@3#4$5%    6^7&8*9 0   ";
  final String row1 = "  ,<fFhHdDkK    jJcCuUlL.>]}";
  final String row2 = "[{oOaAnNtTgG    mMsSeErRiI-_";
  final String row3 = "( qQxXbBpPzZ    yYwW'\"vV;:) ";
  final String row4 = "                            ";

  public MTGAPLayout() {
    super("MTGA");
    assignKeyValues(row0 + row1 + row2 + row3 + row4);
  }
}
