package com.mycompany.myapplicationserver;

import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.Http2DataFrame;
import io.netty.handler.codec.http2.DefaultHttp2Headers;
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;
import io.netty.handler.codec.http2.DefaultHttp2DataFrame;

@Sharable
public class MyFileHandler extends MyErrorHandler {

  private Logger logger = LoggerFactory.getLogger(MyFileHandler.class);

  private ByteBuf content;

  private String contentType;

  private String eTag;

  public MyFileHandler(Path path) throws Exception {

    byte[] bytes = Files.readAllBytes(path);
    content = Unpooled.unreleasableBuffer(Unpooled.wrappedBuffer(bytes));

    contentType = URLConnection.guessContentTypeFromName(path.toString());

    MessageDigest md = MessageDigest.getInstance("SHA-256");
    byte[] digest = md.digest(bytes);
    eTag = HexFormat.of().formatHex(digest);

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

    if (msg instanceof Http2HeadersFrame) {

      Http2HeadersFrame headersFrame = (Http2HeadersFrame) msg;

      Http2Headers headers = headersFrame.headers();

      CharSequence method = headers.method();

      if (method != null && method.toString() == "GET") {

        CharSequence ifNoneMatch = headers.get("if-none-match");

        int statusCode = (ifNoneMatch != null && Arrays.binarySearch(ifNoneMatch.toString().split("\\s*,\\s*"), eTag) >= 0) ? 304 : 200;

        Http2Headers headers2 = new DefaultHttp2Headers();
        headers2.status(String.valueOf(statusCode));
        headers2.set("content-type", contentType);
        headers2.set("etag", eTag);

        Http2HeadersFrame headersFrame2;

        Http2DataFrame dataFrame2;

        switch (statusCode) {

          case 200:

            headersFrame2 = new DefaultHttp2HeadersFrame(headers2);

            dataFrame2 = new DefaultHttp2DataFrame(content, true);

            ctx.write(headersFrame2);
            ctx.write(dataFrame2);
            ctx.flush();

            break;

          case 304:

            headersFrame2 = new DefaultHttp2HeadersFrame(headers2, true);

            ctx.write(headersFrame2);
            ctx.flush();

            break;

        }

        logger.info("{} {} {} {}", headers.get("x-forwarded-for"), headers.method(), headers.path(), statusCode);

      } else {

        throw new Exception("501");

      }

    }

  }

}

