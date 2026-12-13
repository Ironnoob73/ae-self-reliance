package dev.hail.ae_crystal_industries.inits;

import appeng.init.client.InitScreens;
import dev.hail.ae_crystal_industries.blocks.blasting_simulation_chamber.BlastingSimulationChamberScreen;
import dev.hail.ae_crystal_industries.blocks.container.ContainerAccessScreen;
import dev.hail.ae_crystal_industries.blocks.container.ContainerInterfaceScreen;
import dev.hail.ae_crystal_industries.blocks.energy_interface.EnergyInterfaceScreen;
import dev.hail.ae_crystal_industries.blocks.sunlight_resonance_generator.SunlightResonanceGeneratorScreen;
import dev.hail.ae_crystal_industries.gui.SetValueScreen;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public class ACIScreens
{
    public static void initScreens(RegisterMenuScreensEvent event) {
        // The style path is resolved by AE2's StyleManager against "assets/ae2/screens/".
        InitScreens.register(event,
                ACIMenus.BLASTING_SIMULATION_CHAMBER_MENU,
                BlastingSimulationChamberScreen::new,
                "/screens/aci_blasting_simulation_chamber.json");
        InitScreens.register(event,
                ACIMenus.SUNLIGHT_RESONANCE_GENERATOR_MENU,
                SunlightResonanceGeneratorScreen::new,
                "/screens/aci_sunlight_resonance_generator.json");
        InitScreens.register(event,
                ACIMenus.ENERGY_INTERFACE_MENU,
                EnergyInterfaceScreen::new,
                "/screens/aci_energy_interface.json");

        InitScreens.register(event, ACIMenus.SET_VALUE_MENU, SetValueScreen::new, "/screens/aci_set_value.json");

        InitScreens.register(event,
                ACIMenus.CONTAINER_ACCESS_MENU,
                ContainerAccessScreen::new,
                "/screens/terminals/aci_container_access.json");

        InitScreens.register(event,
                ACIMenus.CONTAINER_INTERFACE_MENU,
                ContainerInterfaceScreen::new,
                "/screens/aci_container_interface.json");
    }
}
