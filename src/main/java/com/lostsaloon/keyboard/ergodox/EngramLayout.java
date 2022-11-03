package com.lostsaloon.keyboard.ergodox;

public class EngramLayout extends ErgodoxEZ {
  final String row0 = "[{1|2=3~4+5<    6>7^8&9%0*]}";
  final String row1 = "  bByYoOuU'(    \")lLdDwWvVzZ";
  final String row2 = "  cCiIeEaA,;    .:hHtTsSnNqQ";
  final String row3 = "  gGxXjJkK-_    ?!rRmMfFpP  ";
  final String row4 = "                      #$@`/\\";

  public EngramLayout() {
    super("Engr");
    assignKeyValues(row0 + row1 + row2 + row3 + row4);
  }
}
