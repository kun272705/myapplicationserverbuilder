package com.mycompany.myoriginserver;

import java.net.URLDecoder;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;

@Sharable
public class MyDispatcher extends Dispatcher {

  private static Logger logger = LoggerFactory.getLogger(MyDispatcher.class);

  private Router router;

  public MyDispatcher(Router router) {

    this.router = router;

  }

  @Override
  public void dispatch(ChannelHandlerContext ctx, Path path) throws Exception {

    ChannelHandler channelHandler = router.route(path);

    if (channelHandler != null) {

      ctx.pipeline().addLast(channelHandler);

    }

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

    if (msg instanceof Http2HeadersFrame) {

      Http2HeadersFrame http2HeadersFrame = (Http2HeadersFrame) msg;

      Http2Headers headers = http2HeadersFrame.headers();

      CharSequence path = headers.path();

      String path2 = path.toString();
      String path3 = URLDecoder.decode(path2, "UTF-8");
      Path path4 = Paths.get(path3);

      dispatch(ctx, path4);

    }

    super.channelRead(ctx, msg);

  }

}

