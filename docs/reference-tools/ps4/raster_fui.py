"""Rasterize native FUI triangle fills for bitmap-only legacy menu adapters.

Coordinates, gradients, colors and scale-grid cuts come from the original movie.
The 4x coverage pass antialiases the authored triangles; no geometry is invented.
"""
import struct
from io import BytesIO
import numpy as np
from PIL import Image, ImageDraw

def shape_records(movie,index):
    nd,_,np_,ns,nb,*_=movie.counts
    shapes=0x98+nd*28+np_*132
    batches=shapes+ns*28
    vertices=batches+nb*44
    _,first,count=struct.unpack_from('<3I',movie.b,shapes+index*28)
    bounds=struct.unpack_from('<4f',movie.b,shapes+index*28+12)
    rows=[]
    for i in range(count):
        at=batches+(first+i)*44
        kind,color,image=struct.unpack_from('<3I',movie.b,at)
        matrix=struct.unpack_from('<6f',movie.b,at+12)
        start,length=struct.unpack_from('<2I',movie.b,at+36)
        points=[struct.unpack_from('<2f',movie.b,vertices+(start+j)*8)for j in range(length)]
        rows.append((kind,color,image,matrix,points))
    return bounds,rows

def raster(movie,index,coverage=4):
    bounds,rows=shape_records(movie,index)
    left,right,top,bottom=bounds
    assert left==top==0 and right==round(right) and bottom==round(bottom),bounds
    width,height=int(right),int(bottom)
    canvas=Image.new('RGBA',(width*coverage,height*coverage))
    yy,xx=np.mgrid[:height*coverage,:width*coverage].astype(np.float64)
    xx=(xx+.5)/coverage;yy=(yy+.5)/coverage
    for kind,color,bitmap,matrix,points in rows:
        assert len(points)%3==0
        mask=Image.new('L',canvas.size);draw=ImageDraw.Draw(mask)
        for i in range(0,len(points),3):
            draw.polygon([(round(x*coverage),round(y*coverage))for x,y in points[i:i+3]],fill=255)
        if kind==1:
            layer=Image.new('RGBA',canvas.size,((color>>24)&255,(color>>16)&255,(color>>8)&255,color&255))
        else:
            assert kind in (3,5),(movie.path,index,kind)
            image=Image.open(BytesIO(movie.images[bitmap]['bytes'])).convert('RGBA')
            b,g,r,a=image.split();image=Image.merge('RGBA',(r,g,b,a))
            tex=np.asarray(image,dtype=np.float64)
            a,b,c,d,tx,ty=matrix;det=a*d-b*c;assert det!=0
            # The FUI fill matrix maps source bitmap pixel edges into shape space.
            u=np.clip((d*(xx-tx)-c*(yy-ty))/det-.5,0,image.width-1)
            v=np.clip((-b*(xx-tx)+a*(yy-ty))/det-.5,0,image.height-1)
            x0=u.astype(int);y0=v.astype(int);x1=np.minimum(x0+1,image.width-1);y1=np.minimum(y0+1,image.height-1)
            fx=(u-x0)[...,None];fy=(v-y0)[...,None]
            pixels=(tex[y0,x0]*(1-fx)+tex[y0,x1]*fx)*(1-fy)+(tex[y1,x0]*(1-fx)+tex[y1,x1]*fx)*fy
            layer=Image.fromarray(np.clip(np.rint(pixels),0,255).astype(np.uint8))
        alpha=np.asarray(layer.getchannel('A'),dtype=np.uint16)*np.asarray(mask,dtype=np.uint16)//255
        layer.putalpha(Image.fromarray(alpha.astype(np.uint8)))
        canvas=Image.alpha_composite(canvas,layer)
    return canvas.resize((width,height),Image.Resampling.LANCZOS)

def tiles(movie,index,grid=None):
    image=raster(movie,index)
    xs=[0,grid[0],grid[1],image.width]if grid and 0<grid[0]<grid[1]<image.width else[0,image.width]
    ys=[0,grid[2],grid[3],image.height]if grid and 0<grid[2]<grid[3]<image.height else[0,image.height]
    for y0,y1 in zip(ys,ys[1:]):
        for x0,x1 in zip(xs,xs[1:]):
            assert all(n==round(n)for n in [x0,x1,y0,y1])
            yield image.crop((int(x0),int(y0),int(x1),int(y1))),[x0,y0,x1-x0,y1-y0]
