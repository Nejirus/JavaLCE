package dev.legacyconsole.worldgen.ps4;

import java.util.Map;

/**
 * Material assignments from the original registered block constructor chains. The two base stores
 * are 0x9209d and 0x92231; BlockState reads them at 0xd06a0. Each context preserves shared material
 * identity across blocks. Property/default/shape initialization is a separate translation.
 */
public final class Ps4BlockMaterials {
  private final Map<Long, Ps4Material> materials = Ps4Materials.initialize();

  public Ps4Material forRegisteredBlock(int blockId) {
    return byAlias(alias(blockId));
  }

  public Ps4Material byAlias(long alias) {
    Ps4Material material = materials.get(alias);
    if (material == null)
      throw new IllegalArgumentException("Unknown PS4 material alias: " + Long.toHexString(alias));
    return material;
  }

  public static long alias(int blockId) {
    switch (blockId) {
      case 0:
      case 217:
      case 255:
      case 365:
        {
          return 0x14188d0L;
        }
      case 1:
      case 4:
      case 7:
      case 14:
      case 15:
      case 16:
      case 21:
      case 23:
      case 24:
      case 43:
      case 44:
      case 45:
      case 48:
      case 49:
      case 52:
      case 56:
      case 61:
      case 62:
      case 67:
      case 70:
      case 73:
      case 74:
      case 77:
      case 87:
      case 98:
      case 108:
      case 109:
      case 112:
      case 113:
      case 114:
      case 116:
      case 120:
      case 121:
      case 128:
      case 129:
      case 130:
      case 139:
      case 153:
      case 155:
      case 156:
      case 158:
      case 159:
      case 168:
      case 172:
      case 173:
      case 179:
      case 180:
      case 181:
      case 182:
      case 201:
      case 202:
      case 203:
      case 204:
      case 205:
      case 206:
      case 213:
      case 215:
      case 216:
      case 218:
      case 219:
      case 220:
      case 221:
      case 222:
      case 223:
      case 224:
      case 225:
      case 226:
      case 227:
      case 228:
      case 229:
      case 230:
      case 231:
      case 232:
      case 233:
      case 234:
      case 235:
      case 236:
      case 237:
      case 238:
      case 239:
      case 240:
      case 241:
      case 242:
      case 243:
      case 244:
      case 245:
      case 246:
      case 247:
      case 248:
      case 249:
      case 250:
      case 251:
      case 259:
      case 260:
      case 264:
      case 265:
      case 266:
      case 267:
      case 268:
      case 291:
      case 292:
      case 293:
      case 311:
      case 312:
      case 322:
      case 323:
      case 324:
      case 325:
      case 326:
      case 327:
      case 328:
      case 329:
      case 330:
      case 331:
      case 332:
      case 333:
      case 334:
      case 335:
      case 336:
      case 352:
      case 353:
      case 355:
      case 356:
      case 359:
      case 360:
        {
          return 0x1418ec0L;
        }
      case 2:
      case 110:
      case 170:
      case 214:
        {
          return 0x1418fe0L;
        }
      case 3:
      case 60:
      case 208:
        {
          return 0x14188f0L;
        }
      case 5:
      case 17:
      case 25:
      case 47:
      case 53:
      case 54:
      case 58:
      case 63:
      case 64:
      case 68:
      case 72:
      case 84:
      case 85:
      case 96:
      case 99:
      case 100:
      case 107:
      case 125:
      case 126:
      case 134:
      case 135:
      case 136:
      case 143:
      case 146:
      case 151:
      case 162:
      case 163:
      case 164:
      case 176:
      case 177:
      case 178:
      case 183:
      case 184:
      case 185:
      case 186:
      case 187:
      case 188:
      case 189:
      case 190:
      case 191:
      case 192:
      case 193:
      case 194:
      case 195:
      case 196:
      case 197:
      case 274:
      case 275:
      case 276:
      case 277:
      case 278:
      case 295:
      case 296:
      case 297:
      case 298:
      case 299:
      case 300:
      case 301:
      case 302:
      case 303:
      case 304:
      case 305:
      case 306:
      case 307:
      case 308:
      case 309:
      case 310:
      case 313:
      case 337:
      case 338:
      case 339:
      case 340:
      case 341:
      case 342:
      case 343:
      case 344:
      case 345:
      case 346:
      case 348:
      case 350:
      case 351:
      case 357:
      case 358:
      case 362:
      case 364:
        {
          return 0x1418890L;
        }
      case 6:
      case 37:
      case 38:
      case 39:
      case 40:
      case 59:
      case 83:
      case 104:
      case 105:
      case 111:
      case 115:
      case 127:
      case 141:
      case 142:
      case 199:
      case 200:
      case 207:
      case 258:
      case 319:
      case 321:
      case 363:
        {
          return 0x1418ff8L;
        }
      case 8:
      case 9:
        {
          return 0x1418330L;
        }
      case 10:
      case 11:
        {
          return 0x1418328L;
        }
      case 12:
      case 13:
      case 88:
      case 252:
        {
          return 0x1419028L;
        }
      case 18:
      case 161:
        {
          return 0x14187a0L;
        }
      case 19:
        {
          return 0x1419010L;
        }
      case 20:
      case 89:
      case 95:
      case 102:
      case 138:
      case 160:
      case 169:
        {
          return 0x1419040L;
        }
      case 22:
      case 41:
      case 42:
      case 57:
      case 71:
      case 101:
      case 117:
      case 118:
      case 133:
      case 137:
      case 147:
      case 148:
      case 152:
      case 154:
      case 167:
      case 210:
      case 211:
      case 347:
      case 349:
      case 354:
        {
          return 0x14183a8L;
        }
      case 26:
      case 35:
        {
          return 0x1419018L;
        }
      case 27:
      case 28:
      case 50:
      case 55:
      case 65:
      case 66:
      case 69:
      case 75:
      case 76:
      case 93:
      case 94:
      case 131:
      case 132:
      case 140:
      case 144:
      case 149:
      case 150:
      case 157:
      case 198:
      case 361:
        {
          return 0x1418310L;
        }
      case 29:
      case 33:
      case 34:
      case 36:
        {
          return 0x14190a8L;
        }
      case 30:
        {
          return 0x14190a0L;
        }
      case 31:
      case 32:
      case 106:
      case 175:
      case 263:
      case 270:
      case 271:
        {
          return 0x1419000L;
        }
      case 46:
        {
          return 0x1419050L;
        }
      case 51:
        {
          return 0x1419020L;
        }
      case 78:
        {
          return 0x1419068L;
        }
      case 79:
      case 212:
        {
          return 0x14188e8L;
        }
      case 80:
        {
          return 0x1419070L;
        }
      case 81:
        {
          return 0x1419078L;
        }
      case 82:
      case 97:
      case 165:
        {
          return 0x1419080L;
        }
      case 86:
      case 91:
      case 103:
      case 257:
        {
          return 0x1419088L;
        }
      case 90:
      case 119:
      case 209:
        {
          return 0x14188d8L;
        }
      case 92:
        {
          return 0x1419098L;
        }
      case 122:
      case 279:
        {
          return 0x1419090L;
        }
      case 123:
      case 124:
        {
          return 0x1419048L;
        }
      case 145:
        {
          return 0x1418fe8L;
        }
      case 166:
        {
          return 0x14190b0L;
        }
      case 171:
        {
          return 0x1419030L;
        }
      case 174:
      case 273:
        {
          return 0x1419060L;
        }
      case 256:
        {
          return 0x1419038L;
        }
      case 269:
        {
          return 0x1419008L;
        }
      case 272:
        {
          return 0x1418ff0L;
        }
      case 320:
        {
          return 0x14190c0L;
        }
      default:
        {
          throw new IllegalArgumentException("Unregistered PS4 block ID: " + blockId);
        }
    }
  }
}
