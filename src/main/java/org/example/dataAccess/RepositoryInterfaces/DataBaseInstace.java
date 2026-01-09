package org.example.dataAccess.RepositoryInterfaces;

import org.example.dataAccess.Database;

public interface DataBaseInstace {
    Database db = Database.getInstance();
}
