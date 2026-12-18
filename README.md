<h3 align="center">menthol</h3>
<p align="center">Minecraft utility mod for anarchy servers</p>


## About

Not a fork! menthol is a utility mod with its own click GUI, event system, command system and plenty of modules

menthol only uses Blaze3D for rendering making it compatible with both the OpenGL and Vulkan backend

menthol doesn't depend on the Fabric API nor any other mod

## Preview
<p align="center">
  <img src="https://github.com/user-attachments/assets/64e1743b-c59c-4af5-b35c-eabd329efbc5" />
</p>

## Usage

Download the jar file from the [releases](https://github.com/tranarchy/menthol/releases) section or build the project from source yourself

Then simply just move the jar file to your Minecraft mods folder

Since menthol is a Fabric mod you will also need the [Fabric Loader](https://fabricmc.net/)

## Building

Linux, macOS and *BSD
```
./gradlew build
```

Windows
```
.\gradlew.bat build
```

You will find the built jar in `build/libs`

## GUI

The default keybind for the click GUI is **Right Shift**

You can change the keybind from the click GUI itself or via this command `.set gui key <key>`

## Other versions

menthol is currently made for version **26.4.x**

If you want to use menthol on a server that runs on another version you can use the [ViaFabricPlus](https://modrinth.com/mod/viafabricplus) mod
