package MapEditor;

import Level.Map;
import Maps.*;
import java.util.ArrayList;

public class EditorMaps {
    public static ArrayList<String> getMapNames() {
        return new ArrayList<String>() {{
            add("TestMap");
            add("TitleScreen");
            add("TutorialMap");
            add("LevelTwo");
            add("Level_Three");
            add("Level_Four");
            add("Level_Five");
            add("Level_Six");
            // add("Level_Seven");
            // add("Level_Eight");
            // add("Level_Nine");
            // add("Level_Ten");
            // add("DemoLevelOneMap");
            add("SecretLevel_One");
            add("SecretLevel_Two");
            add("SecretLevel_Three");
        }};
    }

    public static Map getMapByName(String mapName) {
        switch(mapName) {
            case "TestMap":
                return new TestMap();
            case "TitleScreen":
                return new TitleScreenMap();
            case "TutorialMap":
                return new TutorialMap();
            case "LevelTwo":
                return new LevelTwo();
            case "Level_Three":
                return new Level_Three();    
            case "Level_Four":
                return new Level_Four();   
            case "Level_Five":
                 return new Level_Five();   
            case "Level_Six":
                return new Level_Six();   
            // case "Level_Seven":
            //     return new Level_Seven();
            // case "Level_Eight":
            //     return new Level_Eight();
            // case "Level_Nine":
            //     return new Level_Nine();
            // case "Level_Ten":
            //     return new Level_Ten();
            // case "DemoLevelOneMap":
            //     return new DemoLevelOneMap();
            case "SecretLevel_One":
                return new SecretLevel_One();
            case "SecretLevel_Two":
                return new SecretLevel_Two();
            case "SecretLevel_Three":
                return new SecretLevel_Three();
            default:
                throw new RuntimeException("Unrecognized map name");
        }
    }
}
