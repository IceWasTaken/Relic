package net.iskyla.relic.common;

import javax.swing.*;
import java.awt.*;
import java.io.PrintWriter;
import java.io.StringWriter;

public class CrashScreen {

	public CrashScreen(Throwable throwable) {
		StringWriter sw = new StringWriter();
		PrintWriter pw = new PrintWriter(sw);
		throwable.printStackTrace(pw);
		String stackTraceString = sw.toString();

		JTextArea textArea = new JTextArea(stackTraceString);
		textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
		textArea.setEditable(false);
		textArea.setLineWrap(true);
		textArea.setWrapStyleWord(true);
		textArea.setBackground(new Color(245, 245, 245));
		textArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JScrollPane scrollPane = new JScrollPane(textArea);
		scrollPane.setPreferredSize(new Dimension(800, 400));

		JFrame frame = new JFrame("Critical Error");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setLayout(new BorderLayout());

		JLabel headerLabel = new JLabel("A critical error occurred:", SwingConstants.LEFT);
		headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		headerLabel.setFont(new Font("Arial", Font.BOLD, 14));
		frame.add(headerLabel, BorderLayout.NORTH);

		frame.add(scrollPane, BorderLayout.CENTER);

		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}
}
