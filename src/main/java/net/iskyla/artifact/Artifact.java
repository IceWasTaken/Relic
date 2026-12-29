package net.iskyla.artifact;

import io.qt.widgets.QApplication;
import net.iskyla.artifact.menu.StartMenu;
import net.iskyla.heirloom.Version;
import net.iskyla.heirloom.application.Application;
import net.iskyla.heirloom.application.ApplicationProperties;

public class Artifact extends Application {

	public Artifact(String[] args) {
		super(new ApplicationProperties(
				"Artifact",
				new Version(0, 0, 1),
				new Version(0, 0, 0),
				args
		));
	}

	static void main(String[] args) {
		Artifact artifact = new Artifact(args);
		artifact.initApplication(artifact);
	}

	@Override
	protected void initApplication(Application application) {
		QApplication.initialize(properties.arguments());

		new StartMenu();

		QApplication.exec();
		QApplication.shutdown();
	}

	@Override
	protected void updateApplication(Application application) {
	}

	@Override
	protected void cleanupApplication(Application application) {

	}
}
