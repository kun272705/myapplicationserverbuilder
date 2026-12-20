package com.mycompany.myfilehandler;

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
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http2.Http2FrameStream;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.Http2DataFrame;
import io.netty.handler.codec.http2.DefaultHttp2Headers;
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;
import io.netty.handler.codec.http2.DefaultHttp2DataFrame;

import com.mycompany.myerrorhandler.ErrorHandler;
import com.mycompany.myerrorhandler.MyErrorHandler;

@Sharable
public class MyFileHandler extends ChannelInboundHandlerAdapter {

  private Logger logger = LoggerFactory.getLogger(MyFileHandler.class);

  private ErrorHandler errorHandler = new MyErrorHandler();

  private String contentType;
  private int contentLength;
  private String eTag;

  private ByteBuf contentBuffer;

  public MyFileHandler(Path path) throws Exception {

    byte[] bytes = Files.readAllBytes(path);
    contentBuffer = Unpooled.wrappedBuffer(bytes);

    contentType = URLConnection.guessContentTypeFromName(path.toString());

    contentLength = bytes.length;

    MessageDigest md = MessageDigest.getInstance("SHA-256");
    byte[] digest = md.digest(bytes);
    eTag = HexFormat.of().formatHex(digest);

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {

    if (msg instanceof Http2HeadersFrame) {

      Http2HeadersFrame headersFrame = (Http2HeadersFrame) msg;

      Http2FrameStream stream = headersFrame.stream();

      Http2Headers headers = headersFrame.headers();

      CharSequence method = headers.method();

      if (method == null || method.toString().toUpperCase() != "GET") {

        errorHandler.handleError(ctx, msg, 405);

      } else {

        CharSequence ifNoneMatch = headers.get(HttpHeaderNames.IF_NONE_MATCH);

        int status = (ifNoneMatch == null || Arrays.binarySearch(ifNoneMatch.toString().split("\\s*,\\s*"), eTag) < 0) ? 200 : 304;

        Http2Headers headers2 = new DefaultHttp2Headers();
        headers2.status(String.valueOf(status));
        headers2.set(HttpHeaderNames.CONTENT_TYPE, contentType);
        headers2.set(HttpHeaderNames.CONTENT_LENGTH, String.valueOf(contentLength));
        headers2.set(HttpHeaderNames.ETAG, eTag);

        Http2HeadersFrame headersFrame2;

        Http2DataFrame dataFrame2;

        switch (status) {

          case 200:

            headersFrame2 = new DefaultHttp2HeadersFrame(headers2);

            dataFrame2 = new DefaultHttp2DataFrame(contentBuffer.retainedDuplicate(), true);

            ctx.write(headersFrame2.stream(stream));
            ctx.writeAndFlush(dataFrame2.stream(stream));

            break;

          case 304:

            headersFrame2 = new DefaultHttp2HeadersFrame(headers2, true);

            ctx.writeAndFlush(headersFrame2.stream(stream));

            break;

        }

        logger.info("{} {} {} {}", ctx.channel().remoteAddress(), headers.method(), headers.path(), status);

      }

    }

  }

}

