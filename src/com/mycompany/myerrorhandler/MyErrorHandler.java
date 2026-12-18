package com.mycompany.myerrorhandler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http2.Http2FrameStream;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.Http2DataFrame;
import io.netty.handler.codec.http2.DefaultHttp2Headers;
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;
import io.netty.handler.codec.http2.DefaultHttp2DataFrame;

@Sharable
public class MyErrorHandler extends ErrorHandler {

  private Logger logger = LoggerFactory.getLogger(MyErrorHandler.class);

  public MyErrorHandler() {

  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {

    logger.warn("Unable to serve the request", cause);

    ctx.close();

  }

  @Override
  public void handleError(ChannelHandlerContext ctx, Http2FrameStream stream, int status) {

    String status2 = HttpResponseStatus.valueOf(status).toString() + "\n";

    byte[] bytes = null;

    try {

      bytes = status2.getBytes("UTF-8");

    } catch (Exception e) {

      logger.warn("Unable to serve the request", e);

    }

    if (bytes != null) {

      String contentType = "text/plain";

      int contentLength = bytes.length;

      Http2Headers headers = new DefaultHttp2Headers();
      headers.status(String.valueOf(status));
      headers.set(HttpHeaderNames.CONTENT_TYPE, contentType);
      headers.set(HttpHeaderNames.CONTENT_LENGTH, String.valueOf(contentLength));

      Http2HeadersFrame headersFrame = new DefaultHttp2HeadersFrame(headers);

      Http2DataFrame dataFrame = new DefaultHttp2DataFrame(Unpooled.copiedBuffer(bytes), true);

      ctx.write(headersFrame.stream(stream));
      ctx.writeAndFlush(dataFrame.stream(stream));

    } else {

      ctx.close();

    }

  }

}

