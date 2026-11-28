package dev.legacyconsole.client.input;

import com.studiohartman.jamepad.ControllerManager;
import com.studiohartman.jamepad.Configuration;

/** Optional native-library smoke test. A physical controller is not required. */
public final class ControllerBackendSmoke {
  public static void main(String[] args) {
    Configuration configuration = new Configuration();
    configuration.loadDatabaseInMemory = true;
    ControllerManager manager = new ControllerManager(configuration,
        "/assets/legacyconsole/controllerdb/gamecontrollerdb.txt");
    manager.initSDLGamepad();
    try {
      System.out.println("SDL2 initialized; controllers: " + manager.getNumControllers());
      for (int index = 0; index < 4; index++)
        System.out.println("Slot " + index + ": " + manager.getState(index).controllerType);
    } finally {
      manager.quitSDLGamepad();
    }
  }
}
