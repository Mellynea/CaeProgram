package com.cheatprogram.ai;

import com.cheatprogram.ai.BuildingDesignWorkshop.*;
import com.google.gson.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

/** Offline data and orchestration regressions, using deterministic responses rather than a model service. */
public final class AiDesignPromptsCheck {
    private static final List<String> LANGUAGES=List.of("zh","zh_tw","en","ja","ko","es","fr","de");
    private static final Pattern REGION=Pattern.compile("authorized bounds are from \\[(\\d+), (\\d+), (\\d+)\\] to \\[(\\d+), (\\d+), (\\d+)\\]");
    private static final List<String> HOUSE_ASSIGNMENTS=List.of("roofline, upper facade", "foundations, circulation, entrances and room furnishings",
            "facade rhythm, interior furnishings", "Add purposeful details and room-specific furnishings",
            "Establish correct foundations, walls, roof, entrances", "Preserve shared architecture, entrance clearances, usable stairs");

    private static void require(boolean value,String reason){if(!value)throw new AssertionError(reason);}

    private static JsonObject sample(String prompt){
        int start=prompt.indexOf('{');require(start>=0,"Missing JSON example");
        boolean quoted=false,escape=false;int depth=0;
        for(int i=start;i<prompt.length();i++){
            char c=prompt.charAt(i);
            if(quoted){if(escape)escape=false;else if(c=='\\')escape=true;else if(c=='\"')quoted=false;}
            else if(c=='\"')quoted=true;
            else if(c=='{')depth++;
            else if(c=='}'&&--depth==0)return JsonParser.parseString(prompt.substring(start,i+1)).getAsJsonObject();
        }
        throw new AssertionError("Incomplete JSON example");
    }

    private static void localizedPrompts(){
        for(String language:LANGUAGES){
            for(Tier tier:Tier.values()){
                String prompt=AiDesignPrompts.building(language,"fixture-1.4",Options.defaults(tier));
                require(prompt.contains("fixture-1.4")&&prompt.contains(tier.name()),"Version or tier not formatted: "+language);
                require(!prompt.contains("%s")&&!prompt.contains("%d"),"Unexpanded format placeholder: "+language);
                BuildingDesignWorkshop.validatePlan(sample(prompt),()->true);
            }
            String noTier=AiDesignPrompts.building(language,"fixture-1.4",null);
            BuildingDesignWorkshop.validatePlan(sample(noTier),()->true);
            String particles=AiDesignPrompts.particles(language,"fixture-1.4","minecraft:end_rod");
            require(particles.contains("minecraft:end_rod")&&sample(particles).getAsJsonArray("rounds").size()==1,"Particle schema changed");
            for(String requirement:List.of("A sailing ship with a mast and sail", "A forest of separated trees", "Recreate the asymmetric scene in the attached image")){
                String previous=fixture("reference").toString();
                String prompt=AiDesignPrompts.exchange(language,"building","fixture-request",1,noTier,requirement,previous,null,"{\"mcpServers\":{}}");
                require(prompt.contains(requirement)&&prompt.contains(previous)&&prompt.contains(noTier),"Export lost subject or previous geometry: "+language);
                require(prompt.contains("fixture-request")&&prompt.contains("mcpServers"),"Export lost MCP request/configuration");
                String resume=AiDesignPrompts.exchange(language,"building","fixture-request",1,noTier,requirement,previous,new JsonObject(),"{}");
                require(resume.contains("fixture-request")&&!resume.contains("%s")&&!resume.contains("%d"),"Resume formatting failed");
            }
        }
        require(AiDesignPrompts.building("unknown-locale","fixture",null).equals(AiDesignPrompts.building("en","fixture",null)),"Fallback language changed");
        System.out.println("DESIGN_PROMPTS_LOCALE_PASS 8 languages x 6 tiers, parseable geometry, MCP export/resume and particle schema");
    }

    private static JsonArray vector(int... values){JsonArray result=new JsonArray();for(int value:values)result.add(value);return result;}
    private static void fill(JsonObject plan,int block,int x0,int y0,int z0,int x1,int y1,int z1){
        JsonObject fill=new JsonObject();fill.add("from",vector(x0,y0,z0));fill.add("to",vector(x1,y1,z1));fill.addProperty("block",block);plan.getAsJsonArray("fills").add(fill);
    }
    private static JsonObject fixture(String kind){
        JsonObject result=JsonParser.parseString("{\"name\":\"Synthetic creation\",\"palette\":[{\"Name\":\"minecraft:air\"},{\"Name\":\"minecraft:oak_planks\"},{\"Name\":\"minecraft:white_wool\"},{\"Name\":\"minecraft:oak_log\"},{\"Name\":\"minecraft:oak_leaves\"},{\"Name\":\"minecraft:red_wool\"}],\"fills\":[]}").getAsJsonObject();
        if(kind.equals("ship")){
            result.add("size",vector(9,7,5));
            fill(result,1,1,0,2,7,0,2);fill(result,1,0,1,1,8,1,3);fill(result,0,1,1,2,7,1,2);
            fill(result,3,4,1,2,4,6,2);fill(result,2,5,3,2,7,5,2);
        }else if(kind.equals("forest")){
            result.add("size",vector(15,7,5));
            for(int x:List.of(2,7,12)){fill(result,3,x,0,2,x,4,2);fill(result,4,x-1,4,1,x+1,6,3);}
        }else{
            result.add("size",vector(7,6,3));
            fill(result,5,0,0,1,1,5,1);fill(result,2,2,0,1,6,1,1);fill(result,1,5,2,0,6,3,0);
        }
        return result;
    }
    private static Map<String,String> voxels(JsonObject plan){
        Map<String,String> result=new HashMap<>();JsonArray palette=plan.getAsJsonArray("palette");
        for(var entry:plan.getAsJsonArray("fills")){
            JsonObject fill=entry.getAsJsonObject();JsonArray from=fill.getAsJsonArray("from"),to=fill.getAsJsonArray("to");
            String block=palette.get(fill.get("block").getAsInt()).getAsJsonObject().get("Name").getAsString();
            for(int x=from.get(0).getAsInt();x<=to.get(0).getAsInt();x++)for(int y=from.get(1).getAsInt();y<=to.get(1).getAsInt();y++)for(int z=from.get(2).getAsInt();z<=to.get(2).getAsInt();z++){
                String key=x+","+y+","+z;if(block.equals("minecraft:air"))result.remove(key);else result.put(key,block);
            }
        }
        return result;
    }
    private static JsonObject emptyPatch(){return JsonParser.parseString("{\"palette\":[{\"Name\":\"minecraft:air\"}],\"fills\":[],\"summary\":\"Verified the subject without adding unrelated geometry\"}").getAsJsonObject();}

    private static void workflow(String kind,String requirement,List<AiImage> images)throws Exception {
        JsonObject geometry=fixture(kind);Map<String,String> original=voxels(geometry);
        List<Snapshot> events=Collections.synchronizedList(new ArrayList<>());
        List<String> prompts=Collections.synchronizedList(new ArrayList<>());
        AtomicInteger planning=new AtomicInteger(),details=new AtomicInteger(),reviews=new AtomicInteger(),chiefs=new AtomicInteger(),imageCalls=new AtomicInteger();
        var workshop=new BuildingDesignWorkshop((system,prompt,references,current,usage)->{
            require(current.getAsBoolean(),"Fixture cancelled unexpectedly");
            require(prompt.contains(requirement),"Original subject request lost in a model stage");
            for(String old:HOUSE_ASSIGNMENTS)require(!prompt.contains(old),"House-only assignment leaked into "+kind+": "+old);
            prompts.add(prompt);usage.accept(new Usage(2,3,5,true));
            if(!references.isEmpty()){
                require(references.size()==images.size()&&references.getFirst().dataUrl().equals(images.getFirst().dataUrl()),"Reference image changed");imageCalls.incrementAndGet();
            }
            if(prompt.contains("COMPLETE base creation plan")){planning.incrementAndGet();return geometry.deepCopy().toString();}
            if(prompt.contains("independent verification pass"))reviews.incrementAndGet();
            else if(prompt.contains("independent agent")){
                details.incrementAndGet();var bounds=REGION.matcher(prompt);require(bounds.find(),"Missing worker bounds");
                int[] size=new int[3];for(int axis=0;axis<3;axis++)size[axis]=geometry.getAsJsonArray("size").get(axis).getAsInt();
                for(int axis=0;axis<3;axis++){int low=Integer.parseInt(bounds.group(axis+1)),high=Integer.parseInt(bounds.group(axis+4));require(0<=low&&low<=high&&high<size[axis],"Invalid subject-region bounds");}
            }else if(prompt.contains("CHIEF COORDINATION"))chiefs.incrementAndGet();
            else throw new AssertionError("Unrecognized model stage");
            return emptyPatch().toString();
        });
        JsonObject result=workshop.run(requirement,null,images,"fixture-1.4","en",new Options(Tier.MEDIUM,3),()->true,events::add);
        BuildingDesignWorkshop.validatePlan(result,()->true);
        require(voxels(result).equals(original)&&result.get("size").equals(geometry.get("size")),"Non-house geometry changed in orchestration");
        require(planning.get()==1&&details.get()==3&&reviews.get()==1&&chiefs.get()==2,"Expected planning, independent workers, review and coordination did not run");
        Snapshot done=events.getLast();
        require(done.phase().equals("complete")&&done.completed()==done.total(),"Unfinished subject workflow");
        require(done.usage().requests()==prompts.size()&&done.usage().totalTokens()==5L*prompts.size(),"Subject workflow usage inaccurate");
        for(Task task:done.tasks())if(task.id().startsWith("agent-")||task.id().startsWith("review-")){
            String role=task.role().toLowerCase(Locale.ROOT);
            require(!role.contains("roof")&&!role.contains("facade")&&!role.contains("furnish")&&!role.contains("entrance")&&!role.contains("stairs"),"Region height forced a house-specific role: "+role);
        }
        if(kind.equals("forest"))for(int x:List.of(4,5,9,10))for(int y=0;y<7;y++)require(!voxels(result).containsKey(x+","+y+",2"),"Forest gap was filled");
        if(!images.isEmpty())require(imageCalls.get()>=4,"Planning/coordination/review lost reference data");
        System.out.println("DESIGN_SUBJECT_WORKFLOW_PASS "+kind+" voxel preservation, independent regions, review, requirements, images and usage");
    }

    private static void ticketRoundTrip()throws Exception {
        String requirement="Recreate a blue ship beside three separated trees";
        JsonObject geometry=fixture("ship");String instructions=AiDesignPrompts.building("zh","fixture-1.4",Options.defaults(Tier.HIGH));
        try(var ticket=AiDesignExchange.open("building",requirement,instructions,geometry.toString(),1,"zh")){
            Path directory=com.cheatprogram.core.Config.directory().resolve("ai-design-exchange");
            JsonObject request=JsonParser.parseString(Files.readString(directory.resolve("request-"+ticket.id()+".json"))).getAsJsonObject();
            require(request.get("requirement").getAsString().equals(requirement)&&request.get("imageCount").getAsInt()==1,"MCP request lost arbitrary subject or reference count");
            require(request.get("instructions").getAsString().equals(instructions)&&request.get("previousPlan").getAsString().equals(geometry.toString()),"MCP request changed instructions/geometry");
            require(ticket.prompt().contains(requirement)&&ticket.prompt().contains(ticket.id()),"Ticket prompt omitted the subject");
            JsonObject result=new JsonObject();result.addProperty("requestId",ticket.id());result.addProperty("kind","building");result.add("design",geometry);
            Files.writeString(directory.resolve("result-"+ticket.id()+".json"),result.toString());
            require(voxels(ticket.poll().orElseThrow()).equals(voxels(geometry)),"MCP poll changed the ship");
        }
        System.out.println("DESIGN_SUBJECT_TICKET_PASS arbitrary request, full prior design, reference count and poll round trip");
    }

    public static void main(String[] args)throws Exception {
        localizedPrompts();
        workflow("ship","Create a sailing ship with a mast and sail, using its silhouette and proportions",List.of());
        workflow("forest","Create separated trees of varied heights with open gaps across a forest",List.of());
        Path imageFile=Files.createTempFile("design-static-reference-",".png");
        try{
            BufferedImage image=new BufferedImage(3,3,BufferedImage.TYPE_INT_ARGB);
            image.setRGB(0,0,0xffff0000);image.setRGB(0,1,0xffff0000);image.setRGB(1,2,0xffffffff);image.setRGB(2,2,0xffffffff);
            ImageIO.write(image,"png",imageFile.toFile());image.flush();
            workflow("reference","Recreate the asymmetric red-and-white arrangement in the attached reference without inventing symmetry",List.of(AiImage.read(imageFile)));
        }finally{Files.deleteIfExists(imageFile);}
        ticketRoundTrip();
        System.out.println("ALL_DESIGN_PROMPTS_CHECKS_PASS no game, display, external model or paid requests");
    }
}
