package dev.legacyconsole.worldgen.ps4;

/** PS4 1.95 LargeHellCaveFeature (0x3e0990), ported from 1.11.2 and checked against the binary. */
public strictfp final class Ps4NetherCaves {
  private final Ps4Random random = new Ps4Random(0);

  public void carve(long seed, int cx, int cz, byte[] blocks) {
    random.setSeed(seed);long a = random.nextLong(), b = random.nextLong();
    for (int x = cx - 8; x <= cx + 8; x++) for (int z = cz - 8; z <= cz + 8; z++) {
      random.setSeed(x * a ^ z * b ^ seed);
      int caves = random.nextInt(random.nextInt(random.nextInt(10) + 1) + 1);
      if (random.nextInt(5) != 0) caves = 0;
      for (int cave = 0; cave < caves; cave++) {
        double px = x * 16 + random.nextInt(16), py = random.nextInt(128), pz = z * 16 + random.nextInt(16);
        int tunnels = 1;
        if (random.nextInt(4) == 0) {
          long roomSeed = random.nextLong();
          tunnel(roomSeed,cx,cz,blocks,px,py,pz,1 + random.nextFloat() * 6,0,0,-1,-1,.5);
          tunnels += random.nextInt(4);
        }
        for (int i = 0; i < tunnels; i++) {
          float yaw = random.nextFloat() * 6.2831855f;
          float pitch = (random.nextFloat() - .5f) * .25f;
          float width = random.nextFloat() * 2 + random.nextFloat();
          tunnel(random.nextLong(),cx,cz,blocks,px,py,pz,width * 2,yaw,pitch,0,0,.5);
        }
      }
    }
  }

  private void tunnel(long seed,int cx,int cz,byte[] blocks,double x,double y,double z,
      float width,float yaw,float pitch,int step,int distance,double heightScale) {
    Ps4Random random = new Ps4Random(seed);
    double middleX = cx * 16 + 8, middleZ = cz * 16 + 8;
    float yawChange = 0, pitchChange = 0;
    if (distance <= 0) distance = 112 - random.nextInt(28);
    boolean room = step == -1;
    if (room) step = distance / 2;
    int split = random.nextInt(distance / 2) + distance / 4;
    boolean steep = random.nextInt(6) == 0;
    for (;step < distance;step++) {
      double radius = 1.5 + Ps4Math.sin(step * (float) Math.PI / distance) * width;
      double yr = radius * heightScale;
      float horizontal = Ps4Math.cos(pitch);
      x += Ps4Math.cos(yaw) * horizontal;y += Ps4Math.sin(pitch);z += Ps4Math.sin(yaw) * horizontal;
      pitch *= steep ? .92f : .7f;
      pitch += pitchChange * .1f;yaw += yawChange * .1f;
      pitchChange *= .9f;yawChange *= .75f;
      pitchChange += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2;
      yawChange += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4;
      if (!room && step == split && width > 1) {
        long child = random.nextLong();
        tunnel(child,cx,cz,blocks,x,y,z,random.nextFloat() * .5f + .5f,yaw - 1.5707964f,pitch * .33333334f,step,distance,1);
        child = random.nextLong();
        tunnel(child,cx,cz,blocks,x,y,z,random.nextFloat() * .5f + .5f,yaw + 1.5707964f,pitch * .33333334f,step,distance,1);
        return;
      }
      if (!room && random.nextInt(4) == 0) continue;
      double dx = x - middleX,dz = z - middleZ,left = distance - step,reach = (width + 2) + 16;
      if (dx * dx + dz * dz - left * left > reach * reach) return;
      if (x < middleX - 16 - radius * 2 || z < middleZ - 16 - radius * 2
          || x > middleX + 16 + radius * 2 || z > middleZ + 16 + radius * 2) continue;
      int x0 = Math.max(0,(int) Math.floor(x - radius) - cx * 16 - 1);
      int x1 = Math.min(16,(int) Math.floor(x + radius) - cx * 16 + 1);
      int z0 = Math.max(0,(int) Math.floor(z - radius) - cz * 16 - 1);
      int z1 = Math.min(16,(int) Math.floor(z + radius) - cz * 16 + 1);
      int y0 = Math.max(1,(int) Math.floor(y - yr) - 1),y1 = Math.min(120,(int) Math.floor(y + yr) + 1);
      boolean lava = false;
      for (int xx = x0;!lava && xx < x1;xx++) for (int zz = z0;!lava && zz < z1;zz++)
        for (int yy = y1 + 1;!lava && yy >= y0 - 1;yy--) {
          if (yy < 0 || yy >= 128) continue;
          int id = blocks[(xx * 16 + zz) * 128 + yy] & 255;
          if (id == 10 || id == 11) lava = true;
          if (yy != y0 - 1 && xx != x0 && xx != x1 - 1 && zz != z0 && zz != z1 - 1) yy = y0;
        }
      if (lava) continue;
      for (int xx = x0;xx < x1;xx++) {
        double xd = (xx + cx * 16 + .5 - x) / radius;
        for (int zz = z0;zz < z1;zz++) {
          double zd = (zz + cz * 16 + .5 - z) / radius;
          for (int yy = y1 - 1;yy >= y0;yy--) {
            double yd = (yy + .5 - y) / yr;
            int index = (xx * 16 + zz) * 128 + yy,id = blocks[index] & 255;
            if (yd > -.7 && yd * yd + zd * zd + xd * xd < 1 && (id == 87 || id == 3 || id == 2)) blocks[index] = 0;
          }
        }
      }
      if (room) break;
    }
  }
}
