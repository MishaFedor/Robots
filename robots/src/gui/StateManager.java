package gui;

import config.ConfigKeeper;
import javax.swing.JInternalFrame;
import java.beans.PropertyVetoException;

public class StateManager
{
    private final ConfigKeeper configKeeper;

    public StateManager(ConfigKeeper configKeeper)
    {
        this.configKeeper = configKeeper;
    }

    public void saveAllWindowsState(MainApplicationFrame frame)
    {
        JInternalFrame[] windows = frame.getAllFrames();

        for (JInternalFrame window : windows)
        {
            String windowId = getWindowId(window);
            if (windowId != null && !windowId.isEmpty())
            {
                saveWindowState(window, windowId);
            }
        }

        configKeeper.save();
    }

    private void saveWindowState(JInternalFrame window, String windowId)
    {
        configKeeper.putInt(windowId + ".x", window.getX());
        configKeeper.putInt(windowId + ".y", window.getY());
        configKeeper.putInt(windowId + ".width", window.getWidth());
        configKeeper.putInt(windowId + ".height", window.getHeight());

        configKeeper.putBoolean(windowId + ".icon", window.isIcon());
        configKeeper.putBoolean(windowId + ".maximized", window.isMaximum());
    }

    public void loadAllWindowsState(MainApplicationFrame frame)
    {
        JInternalFrame[] windows = frame.getAllFrames();

        for (JInternalFrame window : windows)
        {
            String windowId = getWindowId(window);
            if (windowId != null && !windowId.isEmpty() && configKeeper.containsKey(windowId + ".x"))
            {
                loadWindowState(window, windowId);
            }
        }
    }

    private void loadWindowState(JInternalFrame window, String windowId)
    {
        int x = configKeeper.getInt(windowId + ".x", window.getX());
        int y = configKeeper.getInt(windowId + ".y", window.getY());
        int width = configKeeper.getInt(windowId + ".width", window.getWidth());
        int height = configKeeper.getInt(windowId + ".height", window.getHeight());

        window.setBounds(x, y, width, height);

        boolean isIcon = configKeeper.getBoolean(windowId + ".icon", false);
        boolean isMaximized = configKeeper.getBoolean(windowId + ".maximized", false);

        try
        {
            if (isIcon)
            {
                window.setIcon(true);
            }
            if (isMaximized)
            {
                window.setMaximum(true);
            }
        }
        catch (PropertyVetoException e)
        {
            System.err.println("Не удалось восстановить состояние окна: " + windowId);
        }
    }

    private String getWindowId(JInternalFrame window)
    {
        Object customId = window.getClientProperty("windowId");
        if (customId instanceof String)
        {
            String customIdStr = (String) customId;
            if (!customIdStr.isEmpty())
            {
                return customIdStr;
            }
        }

        return window.getClass().getName();
    }
}
