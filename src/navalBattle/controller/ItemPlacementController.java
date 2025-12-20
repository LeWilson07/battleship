package navalBattle.controller;

import navalBattle.model.objects.Weapon;

import java.util.HashSet;
import java.util.Set;

public class ItemPlacementController {

    private Weapon _selectedItem;
    private final Set<Class<? extends Weapon>> _placedItems = new HashSet<>();

    public void selectItem(Weapon weapon) {
        // ❌ déjà posé → refus
        if (_placedItems.contains(weapon.getClass())) {
            return;
        }
        this._selectedItem = weapon;
    }

    public Weapon getSelectedItem() {
        return _selectedItem;
    }

    public boolean canPlace() {
        return _selectedItem != null
                && !_placedItems.contains(_selectedItem.getClass());
    }

    public void consume() {
        if (_selectedItem != null) {
            _placedItems.add(_selectedItem.getClass());
            _selectedItem = null;
        }
    }

    public boolean isFinished() {
        return _placedItems.size() == 2;
    }

    public boolean isAlreadyPlaced(Class<? extends Weapon> weaponClass) {
        return _placedItems.contains(weaponClass);
    }
}
