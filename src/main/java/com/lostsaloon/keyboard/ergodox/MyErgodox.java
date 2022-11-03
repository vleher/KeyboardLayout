package com.lostsaloon.keyboard.ergodox;

public class MyErgodox extends ErgodoxEZ {

  final String row0 = "  1!2@3#4$5%    6^7&8*9 0   ";
  final String row1 = "`~[{yYoOuUjJ'\"  xXlLdDfF]}\\|";
  final String row2 = "pPwWiIeEaAgG    rRhHtTsSnNcC";
  final String row3 = "( bBkKzZ,<=+;  -/?.>qQmMvV) ";
  final String row4 = "     :                  \"   ";

  public MyErgodox() {
    super("Mine");
    assignKeyValues(row0 + row1 + row2 + row3 + row4);
  }
}
