package vn.shinnono;

import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import vn.shinnono.modules.EasyPlaceModule;

public class Shinnono extends MeteorAddon {
    public static final Category CATEGORY = new Category("Shinnono");

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public void onInitialize() {
        Modules.get().add(new EasyPlaceModule());
    }

    @Override
    public String getPackage() {
        return "vn.shinnono";
    }
}
