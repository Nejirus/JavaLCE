package dev.legacyconsole.worldgen;

import static org.junit.Assert.*;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.profiler.Profiler;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.*;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import org.junit.*;

public class LegacyNetherBorderTest {
  @BeforeClass public static void bootstrap() { Bootstrap.register(); }

  @Test public void dimensionsMatchTheRecoveredPs4SizeTableAndChunkRounding() {
    int[] widths={288,352,512,640},scales={3,3,6,8};
    for(Ps4WorldSize size:Ps4WorldSize.values()) {
      assertEquals(widths[size.ordinal()],size.netherBlocks());
      assertEquals(scales[size.ordinal()],size.netherScale);
      TestWorld world=new TestWorld(size,true,-1);
      LegacyWorldEvents.applyBorder(world,size);
      assertEquals(-widths[size.ordinal()]/2,world.getWorldBorder().minX(),0);
      assertEquals(widths[size.ordinal()]/2,world.getWorldBorder().maxZ(),0);
      assertEquals(0,world.getWorldBorder().getDamageAmount(),0);
    }
  }

  @Test public void allSidesAndCornersAreSealedAtEveryHeightWithoutTouchingTheInteriorOrExterior() {
    for(Ps4WorldSize size:Ps4WorldSize.values()) {
      int half=size.netherChunks()/2;
      assertNull(LegacyNetherBorder.mask(size,0,0));
      assertNull(LegacyNetherBorder.mask(size,-half-1,0));
      assertNull(LegacyNetherBorder.mask(size,half,0));
      for(int cx=-half;cx<half;cx++)for(int cz=-half;cz<half;cz++) {
        if(!LegacyNetherBorder.boundaryChunk(size,cx,cz))continue;
        byte[] mask=LegacyNetherBorder.mask(size,cx,cz);
        assertArrayEquals(mask,LegacyNetherBorder.mask(size,cx,cz));
        for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<128;y++) {
          boolean edge=cx==-half&&x==0||cx==half-1&&x==15||cz==-half&&z==0||cz==half-1&&z==15;
          boolean band=cx==-half&&x<4||cx==half-1&&x>11||cz==-half&&z<4||cz==half-1&&z>11;
          int value=mask[(x*16+z)*128+y];
          if(edge)assertEquals("Unsealed side or corner",1,value);
          if(!band)assertEquals("Wall exceeded native four-cell band",0,value);
        }
      }
    }
  }

  @Test public void creativeAndSurvivalBedrockClicksAndServerBreaksAreDeniedOnlyInLegacyNether() {
    LegacyNetherBorder handler=new LegacyNetherBorder();
    for(boolean legacy:new boolean[]{false,true})for(int dim:new int[]{-1,0,1}) {
      TestWorld world=new TestWorld(Ps4WorldSize.CLASSIC,legacy,dim);
      EntityPlayer player=new EntityPlayer(world,new GameProfile(UUID.randomUUID(),"Nether test")) {
        public boolean isSpectator(){return false;}
        public boolean isCreative(){return capabilities.isCreativeMode;}
      };
      for(boolean creative:new boolean[]{false,true})for(boolean bedrock:new boolean[]{false,true}) {
        world.block=bedrock?Blocks.BEDROCK.getDefaultState():Blocks.NETHERRACK.getDefaultState();
        player.capabilities.isCreativeMode=creative;
        boolean deny=legacy&&dim==-1&&bedrock;
        // Forge's runtime Event transformer normally supplies this override;
        // the plain JUnit class loader does not run that transformer.
        PlayerInteractEvent.LeftClickBlock click=new PlayerInteractEvent.LeftClickBlock(player,BlockPos.ORIGIN,EnumFacing.UP,Vec3d.ZERO) {
          @Override public boolean isCancelable(){return true;}
        };
        handler.click(click);assertEquals(deny,click.isCanceled());
        BlockEvent.BreakEvent breaking=new BlockEvent.BreakEvent(world,BlockPos.ORIGIN,world.block,player) {
          @Override public boolean isCancelable(){return true;}
        };
        handler.breaking(breaking);assertEquals(deny,breaking.isCanceled());
      }
    }
  }

  @Test public void portalRatiosAreScopedToLegacyNetherAndTheSavedWorldSize() {
    for(Ps4WorldSize size:Ps4WorldSize.values()) {
      TestWorld world=new TestWorld(size,true,-1);
      assertEquals(size.netherScale,LegacyNetherBorder.movementFactor(8,world.provider),0);
      assertEquals(8,LegacyNetherBorder.movementFactor(8,new TestWorld(size,false,-1).provider),0);
      assertEquals(1,LegacyNetherBorder.movementFactor(1,new TestWorld(size,true,0).provider),0);
      assertEquals(1,LegacyNetherBorder.movementFactor(1,new TestWorld(size,true,1).provider),0);
    }
  }

  @Test public void secondaryDimensionWrappersReadTheSavedOverworldOptions() {
    for(Ps4WorldSize size:Ps4WorldSize.values()) {
      TestWorld world=new TestWorld(size,true,-1);
      WorldInfo wrapped=new DerivedWorldInfo(new DerivedWorldInfo(world.getWorldInfo()));
      net.minecraftforge.fml.relauncher.ReflectionHelper.setPrivateValue(
          World.class,world,wrapped,"worldInfo","field_72986_A");
      assertSame(size,LegacyWorldSettings.forWorld(world).size);
      assertEquals(size.netherScale,LegacyNetherBorder.movementFactor(8,world.provider),0);
    }
  }

  static final class TestWorld extends World {
    IBlockState block=Blocks.BEDROCK.getDefaultState();
    TestWorld(Ps4WorldSize size,boolean legacy,int dimension) {
      super(new SaveHandlerMP(),new WorldInfo(new WorldSettings(15,GameType.CREATIVE,false,false,
          legacy?LegacyWorldType.INSTANCE:WorldType.DEFAULT).setGeneratorOptions(new LegacyWorldSettings(size,Ps4BiomeScale.SMALL).toJson()),"Nether test"),
          dimension==-1?new WorldProviderHell():dimension==1?new WorldProviderEnd():new WorldProviderSurface(),new Profiler(),false);
      provider.setDimension(dimension);provider.setWorld(this);
    }
    protected IChunkProvider createChunkProvider(){return null;}
    protected boolean isChunkLoaded(int x,int z,boolean allowEmpty){return false;}
    @Override public IBlockState getBlockState(BlockPos pos){return block;}
  }
}
