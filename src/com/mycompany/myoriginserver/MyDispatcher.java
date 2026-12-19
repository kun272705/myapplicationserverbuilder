package com.mycompany.myoriginserver;

import java.net.URLDecoder;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http2.Http2FrameStream;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;

import com.mycompany.myerrorhandler.ErrorHandler;
import com.mycompany.myerrorhandler.MyErrorHandler;

@Sharable
public class MyDispatcher extends Dispatcher {

  private Logger logger = LoggerFactory.getLogger(MyDispatcher.class);

  private Router router;

  private ErrorHandler errorHandler = new MyErrorHandler();

  public MyDispatcher(Router router) {

    this.router = router;

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {

    if (msg instanceof Http2HeadersFrame) {

      Http2HeadersFrame headersFrame = (Http2HeadersFrame) msg;

      Http2FrameStream stream = headersFrame.stream();

      Http2Headers headers = headersFrame.headers();

      CharSequence path = headers.path();

      if (path == null || path.length() == 0 || path.charAt(0) != '/') {

        errorHandler.handleError(ctx, stream, 403);

      } else {

        String path2 = path.toString();

        String path3 = null;

        try {

          path3 = URLDecoder.decode(path2, "UTF-8");

        } catch (Exception _) {

        }

        if (path3 != null) {

          dispatch(ctx, stream, path3);

        } else {

          errorHandler.handleError(ctx, stream, 400);

        }

      }

    }

    ctx.fireChannelRead(msg);

  }

  @Override
  public void dispatch(ChannelHandlerContext ctx, Http2FrameStream stream, String path) {

    ChannelHandler channelHandler = router.route(path);

    if (channelHandler != null) {

      ctx.pipeline().addAfter("dispatcher", "channelHandler", channelHandler);

    } else {

      errorHandler.handleError(ctx, stream, 404);

    }

  }

}

