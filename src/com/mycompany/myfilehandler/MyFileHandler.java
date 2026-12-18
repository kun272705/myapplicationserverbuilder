package com.mycompany.myfilehandler;

import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http2.Http2FrameStream;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.DefaultHttp2DataFrame;
import io.netty.handler.codec.http2.DefaultHttp2Headers;
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;

@Sharable
public class MyFileHandler extends ChannelInboundHandlerAdapter {

  private Logger logger = LoggerFactory.getLogger(MyFileHandler.class);

  public MyFileHandler(Path path) throws Exception {

    String contentType = URLConnection.guessContentTypeFromName(path.toString());

    byte[] bytes = Files.readAllBytes(path);
    ByteBuf content = Unpooled.copiedBuffer(bytes);

    long contentLength = bytes.length;

    MessageDigest md = MessageDigest.getInstance("SHA-256");
    byte[] hashCode = md.digest(bytes);
    String eTag = HexFormat.of().formatHex(hashCode);

    this.content = content;
    this.contentLength = contentLength;
    this.eTag = eTag;
logger.info(eTag);

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

    if (msg instanceof Http2HeadersFrame) {

      Http2HeadersFrame headersFrame = (Http2HeadersFrame) msg;

      /*
      Http2Headers headers = headersFrame.headers();

      CharSequence method = headers.method();

      CharSequence ifNoneMatch = headers.get(HttpHeaderNames.IF_NONE_MATCH);
      */

      Http2FrameStream stream = headersFrame.stream();

      Http2Headers headers = new DefaultHttp2Headers();
      headers.status("200");
      headers.add(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8");
      headers.setLong(HttpHeaderNames.CONTENT_LENGTH, contentLength);
      headers.set(HttpHeaderNames.ETAG, eTag);
      Http2HeadersFrame headersFrame2 = new DefaultHttp2HeadersFrame(headers);

      ctx.write(headersFrame2.stream(stream));
      ctx.write(new DefaultHttp2DataFrame(content.retainedDuplicate(), true).stream(stream));
      ctx.flush();
      content.retain();

    }

  }

}

