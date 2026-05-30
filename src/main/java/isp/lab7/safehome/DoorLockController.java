package isp.lab7.safehome;

import java.util.HashMap;
import java.util.Map;

public class DoorLockController implements ControllerInterface {
    private Map<String, String> tenants = new HashMap<>();
    private DoorStatus doorStatus = DoorStatus.CLOSE;
    private int failedAttempts = 0;
    private boolean locked = false;

    @Override
    public DoorStatus enterPin(String pin) throws Exception {
        if (pin.equals(MASTER_KEY)) {
            locked = false;
            failedAttempts = 0;
            doorStatus = DoorStatus.OPEN;
            return doorStatus;
        }

        if (locked) {
            throw new TooManyAttemptsException();
        }

        if (!tenants.containsKey(pin)) {
            failedAttempts++;

            if (failedAttempts >= 3) {
                locked = true;
                throw new TooManyAttemptsException();
            }

            throw new InvalidPinException();
        }

        failedAttempts = 0;

        if (doorStatus == DoorStatus.CLOSE) {
            doorStatus = DoorStatus.OPEN;
        } else {
            doorStatus = DoorStatus.CLOSE;
        }

        return doorStatus;
    }

    @Override
    public void addTenant(String pin, String name) throws Exception {
        if (tenants.containsValue(name)) {
            throw new TenantAlreadyExistsException();
        }

        tenants.put(pin, name);
    }

    @Override
    public void removeTenant(String name) throws Exception {
        String pinToRemove = null;

        for (Map.Entry<String, String> entry : tenants.entrySet()) {
            if (entry.getValue().equals(name)) {
                pinToRemove = entry.getKey();
                break;
            }
        }

        if (pinToRemove == null) {
            throw new TenantNotFoundException();
        }

        tenants.remove(pinToRemove);
    }
}