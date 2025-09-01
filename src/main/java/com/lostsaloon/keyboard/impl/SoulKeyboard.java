package com.lostsaloon.keyboard.impl;

public class SoulKeyboard extends GenericKeyboard {
	final char[][] soulLayout = new char[][] {
			{'a', 'A', 's', 'S', 'r', 'R', 't', 'T', 'g', 'G', ' ', ' ', 'j', 'J', 'f', 'F', 'n',
					'N', 'e', 'E', 'i', 'I', 'o', 'O'},
			{'q', 'Q', 'w', 'W', 'l', 'L', 'd', 'D', 'p', 'P', '[', '{', ']', '}', 'k', 'K', 'm',
					'M', 'u', 'U', 'y', 'Y', ';', ':'},
			{' ', ' ', 'z', 'Z', 'x', 'X', 'c', 'C', 'v', 'V', '&', '`', ' ', ' ', 'b', 'B', 'h',
					'H', ',', '<', '.', '>', '/', '?'},
			{'1', '!', '2', '@', '3', '#', '4', '$', '5', '%', '[', '{', ']', '}', '6', '^', '7',
					'&', '8', '*', '9', '(', '0', ')'}};

	public SoulKeyboard() {
		super("Soul");
		initializeLayout(soulLayout);
	}
}
