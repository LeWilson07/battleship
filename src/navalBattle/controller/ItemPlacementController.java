package navalBattle.controller;

import navalBattle.model.objects.Weapon;
import navalBattle.model.objects.WeaponType;

import java.util.HashSet;
import java.util.Set;

public class ItemPlacementController {

    private Weapon _selectedItem;
    private final Set<WeaponType> _placedItemTypes = new HashSet<>();

    public void selectItem(Weapon weapon) {
        if (weapon == null) return;

        if (_placedItemTypes.contains(weapon.getType())) {
            System.out.println("Refus : L'item " + weapon.getName() + " a déjà été placé.");
            return;
        }

        this._selectedItem = weapon;
    }

    public Weapon getSelectedItem() {
        return _selectedItem;
    }

    public boolean canPlace() {
        return _selectedItem != null
                && !_placedItemTypes.contains(_selectedItem.getType());
    }


    public void consume() {
        if (_selectedItem != null) {
            _placedItemTypes.add(_selectedItem.getType());
            _selectedItem = null;
        }
    }

    public boolean isFinished() {
        return _placedItemTypes.size() >= 2;
    }

    public boolean isTypePlaced(WeaponType type) {
        return _placedItemTypes.contains(type);
    }
}