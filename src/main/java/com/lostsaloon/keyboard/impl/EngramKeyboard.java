package com.lostsaloon.keyboard.impl;

public class EngramKeyboard extends GenericKeyboard {

	final char[][] engramLayout = new char[][] {
			{'c', 'C', 'i', 'I', 'e', 'E', 'a', 'A', ',', ';', 'q', 'Q', '[', '{', '.', ':', 'h',
					'H', 't', 'T', 's', 'S', 'n', 'N'},
			{'b', 'B', 'y', 'Y', 'o', 'O', 'u', 'U', '\'', '(', 'z', 'Z', '#', '$', '"', ')', 'l',
					'L', 'd', 'D', 'w', 'W', 'v', 'V'},
			{'g', 'G', 'x', 'X', 'j', 'J', 'k', 'K', '-', '_', '&', '`', ' ', ' ', '?', '!', 'r',
					'R', 'm', 'M', 'f', 'F', 'p', 'P'},
			{'1', '|', '2', '=', '3', '~', '4', '+', '5', '<', '/', '\\', ']', '}', '6', '>', '7',
					'^', '8', '&', '9', '%', '0', '*'}};

	public EngramKeyboard() {
		super("Eng");
		initializeLayout(engramLayout);
	}
}
