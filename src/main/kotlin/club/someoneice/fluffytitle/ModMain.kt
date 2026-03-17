package club.someoneice.fluffytitle

import club.someoneice.wolftail.Toasts
import club.someoneice.wolftail.style.StyleFont
import club.someoneice.wolftail.style.StyleToast
import cpw.mods.fml.common.FMLCommonHandler
import cpw.mods.fml.common.Loader
import cpw.mods.fml.common.Mod
import cpw.mods.fml.common.ModClassLoader
import cpw.mods.fml.common.event.FMLPreInitializationEvent
import cpw.mods.fml.common.eventhandler.SubscribeEvent
import cpw.mods.fml.common.gameevent.TickEvent
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Gui
import net.minecraft.client.resources.I18n
import net.minecraft.init.Blocks
import net.minecraft.init.Items
import net.minecraft.item.Item
import net.minecraft.util.ResourceLocation
import net.minecraftforge.common.MinecraftForge
import project.studio.manametalmod.ManaMetalMod
import project.studio.manametalmod.blocks.BlockCloudSky
import project.studio.manametalmod.entity.nbt.ManaMetalModRoot
import project.studio.manametalmod.itemAndBlockCraft.ItemCraft
import project.studio.manametalmod.itemAndBlockCraft.ItemCraft10
import project.studio.manametalmod.itemAndBlockCraft.ItemCraft5
import project.studio.manametalmod.itemAndBlockCraft.ItemCraft6
import project.studio.manametalmod.itemAndBlockCraft.ItemCraft7
import project.studio.manametalmod.itemAndBlockCraft.ItemCraft8
import project.studio.manametalmod.itemAndBlockCraft.ItemCraft9
import project.studio.manametalmod.skyadventure.SkyAdventureCore
import scala.`App$class`.args
import java.awt.Color

@Mod(modid = ModMain.MODID, dependencies = "required-after:wolftail;after:manametalmod")
class ModMain {
  companion object {
    const val MODID = "fluffytitle"
    var M3: Boolean = false

    private fun drawText(pString: String, pGui: Gui, x: Int, y: Int, args: Map<String, Any>) {
      StyleFont.INSTANCE.drawString(pString, pGui, x, y,
        mapOf(
          "color" to (
              when(args["flag"].toString()) {
                "title" -> Color.YELLOW
                "text" -> Color.WHITE
                else -> Color.WHITE
              }
              ).rgb,
          "shadow" to true,
          "shadowColor" to Color.BLACK.rgb
        )
      )
    }

    val VANILLA = ResourceLocation(MODID, "textures/gui/Vanilla.png")
    val MANAMETAL = ResourceLocation(MODID, "textures/gui/ManaMetal.png")

    val OVERWORLD = StyleVanilla(0)
    val NETHER = StyleVanilla(1)
    val THE_END = StyleVanilla(2)

    val PEACE = StyleMana(0)
    val ANCIENT = StyleMana(1)
    val SKY = StyleMana(2)
    val DARK = StyleMana(3)
    val PYRAMID = StyleMana(4)
    val UNDEAD = StyleMana(5)

    class StyleVanilla(index: Int): StyleToast(
      0, (index * 32), 160, 32, VANILLA
    ) {
      override fun drawString(pString: String, pGui: Gui, x: Int, y: Int, args: Map<String, Any>) =
        drawText(pString, pGui, x, y, args)
    }

    class StyleMana(index: Int): StyleToast(
      0, (index * 32), 160, 32, MANAMETAL
    ) {
      override fun drawString(pString: String, pGui: Gui, x: Int, y: Int, args: Map<String, Any>) =
        drawText(pString, pGui, x, y, args)
    }
  }

  var worldId: Int = -114514
  var biomeId: Int = -1919810

  val BiomeMap = mapOf(
    "Ocean" to Items.water_bucket,
    "Desert" to Item.getItemFromBlock(Blocks.sand),
    "River" to Items.water_bucket,
    "Hell" to Item.getItemFromBlock(Blocks.netherrack),
    "FrozenOcean" to Item.getItemFromBlock(Blocks.ice),
    "FrozenRiver" to Item.getItemFromBlock(Blocks.ice),
    "Ice Plains" to Items.snowball,
    "Ice Mountains" to Items.snowball,
    "MushroomIsland" to Item.getItemFromBlock(Blocks.brown_mushroom),
  )

  @Mod.EventHandler
  fun preInit(event: FMLPreInitializationEvent) {
    M3 = Loader.isModLoaded("manametalmod")
    MinecraftForge.EVENT_BUS.register(this)
    FMLCommonHandler.instance().bus().register(this)
  }

  @SubscribeEvent
  fun clientTickEvent(event: TickEvent.ClientTickEvent) {
    if (event.phase == TickEvent.Phase.START) {
      return
    }

    val player = Minecraft.getMinecraft().thePlayer ?: return

    val world = player.worldObj
    val biome = world.getBiomeGenForCoordsBody(player.posX.toInt(), player.posZ.toInt())

    val worldId = world.provider.dimensionId
    val biomeId = biome.biomeID
    if (worldId == this.worldId && biomeId == this.biomeId) {
      checker()
      return
    }

    val worldName = world.provider.dimensionName

    val toast = Toasts.create(
      I18n.format(worldName),
      getBiomeName(worldName) ?: I18n.format(biome.biomeName),
      getStyle(worldName),
      icon(worldName) ?: BiomeMap[biome.biomeName] ?: Items.leather_boots,
      0
    )

    this.worldId = worldId
    this.biomeId = biomeId

    Toasts.addToast(toast)
  }

  private fun icon(worldName: String): Item? {
    if (!M3) {
      return null
    }

    return when(worldName) {
      "WorldUndeadGrave" -> Items.bone
      "WorldAncientEmpire" -> ItemCraft10.ingotTrueAncientThulium
      "WorldPyramid" -> Items.gold_ingot
      "WorldInstanceDungeon" -> Items.iron_sword
      "ManaWorldSky" -> Item.getItemFromBlock(ItemCraft10.BlockCloudSkys)
      "WorldAncient" -> ManaMetalMod.ingotThulium
      "WorldFARAncient" -> Items.clock
      "WorldOldJungle" -> Items.clock
      else -> null
    }
  }

  private fun getBiomeName(worldName: String): String? {
    if (!M3) {
      return null
    }

    return when(worldName) {
      "WorldUndeadGrave", "WorldAncientEmpire", "WorldPyramid" -> I18n.format("BiomeRoom")
      "WorldInstanceDungeon" -> I18n.format("BiomeWorldInstanceDungeon")
      "ManaWorldSky" -> I18n.format("BiomeManaWorldSky")
      "WorldAncient" -> I18n.format("BiomeWorldAncient")
      "WorldFARAncient" -> I18n.format("BiomeWorldFARAncient")
      "WorldOldJungle" -> I18n.format("BiomeWorldOldJungle")
      else -> null
    }
  }

  private fun getStyle(worldName: String): StyleToast {
    return when(worldName) {
      "Overwrold" -> OVERWORLD
      "Nether" -> NETHER
      "WorldEnderM3", "The End" -> THE_END
      "WorldPyramid" -> PYRAMID
      "WorldUndeadGrave", "WorldInstanceDungeon" -> UNDEAD
      "ManaWorldSky" -> SKY
      "WorldAncientEmpire", "WorldAncient" -> DARK
      "WorldOldJungle", "WorldFARAncient" -> ANCIENT

      else -> OVERWORLD
    }
  }

  private fun checker() {
    val player = Minecraft.getMinecraft().thePlayer!!

  }
}