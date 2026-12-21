/*
 * Copyright (c) 2026 The Go Authors. All rights reserved.
 *
 * Use of this source code is governed by a BSD-style
 * license that can be found in the LICENSE file.
 */
// Generated at 2026-12-17T22:49:43.117005Z by Java 25.0.4.1 using Unicode version 18.0.0.0.
// Do not change this file, your edits will be lost. Instead change UnicodeTablesGenerator.java.
package com.google.re2j;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

final class UnicodeTables {
  private static final ConcurrentMap<String, int[]> categories = new ConcurrentHashMap<>();

  private static final ConcurrentMap<String, int[]> scripts = new ConcurrentHashMap<>();

  private static final ConcurrentMap<String, int[]> foldScript = new ConcurrentHashMap<>();

  private static final ConcurrentMap<String, int[]> foldCategories = new ConcurrentHashMap<>();

  private static final String CATEGORY_INDEX =
      " Cc:0 Cf:6 Co:80 Cs:99 Ll:107 Lm:599 Lo:823 Lt:2201 Lu:2224 Mc:2680 Me:3179"
          + " Mn:3198 Nd:4125 Nl:4351 No:4402 Pc:4622 Pd:4643 Pe:4698 Pf:4797 Pi:4818 Po:4841"
          + " Ps:5373 Sc:5480 Sk:5547 Sm:5635 So:5816 Zl:6321 Zp:6326 Zs:6331 ";

  private static final String SCRIPT_INDEX =
      " Adlam:6355 Ahom:6366 Anatolian_Hieroglyphs:6376 Arabic:6383 Armenian:6509"
          + " Avestan:6522 Balinese:6531 Bamum:6540 Bassa_Vah:6552 Batak:6560 Bengali:6568"
          + " Beria_Erfe:6607 Bhaiksuki:6615 Bopomofo:6627 Brahmi:6638 Braille:6649"
          + " Buginese:6655 Buhid:6662 Canadian_Aboriginal:6667 Carian:6682"
          + " Caucasian_Albanian:6689 Chakma:6698 Cham:6707 Cherokee:6719 Chorasmian:6732"
          + " Common:6738 Coptic:7219 Cuneiform:7230 Cypriot:7248 Cypro_Minoan:7264"
          + " Cyrillic:7271 Deseret:7311 Devanagari:7318 Dives_Akuru:7336 Dogra:7357"
          + " Duployan:7364 Egyptian_Hieroglyphs:7379 Elbasan:7390 Elymaic:7396 Ethiopic:7402"
          + " Garay:7489 Georgian:7499 Glagolitic:7524 Gothic:7543 Grantha:7549 Greek:7582"
          + " Gujarati:7675 Gunjala_Gondi:7707 Gurmukhi:7723 Gurung_Khema:7761 Han:7768"
          + " Hangul:7849 Hanifi_Rohingya:7895 Hanunoo:7903 Hatran:7908 Hebrew:7918"
          + " Hiragana:7946 Imperial_Aramaic:7970 Inherited:7978 Inscriptional_Pahlavi:8075"
          + " Inscriptional_Parthian:8083 Javanese:8091 Jurchen:8101 Kaithi:8111 Kannada:8120"
          + " Katakana:8149 Kawi:8196 Kayah_Li:8206 Kharoshthi:8214 Khitan_Small_Script:8234"
          + " Khmer:8249 Khojki:8262 Khudawadi:8271 Kirat_Rai:8280 Lao:8287 Latin:8315"
          + " Lepcha:8424 Limbu:8434 Linear_A:8448 Linear_B:8459 Lisu:8479 Lycian:8489"
          + " Lydian:8495 Mahajani:8503 Makasar:8509 Malayalam:8515 Mandaic:8533"
          + " Manichaean:8540 Marchen:8548 Masaram_Gondi:8558 Medefaidrin:8578"
          + " Meetei_Mayek:8585 Mende_Kikakui:8596 Meroitic_Cursive:8605"
          + " Meroitic_Hieroglyphs:8616 Miao:8622 Modi:8634 Mongolian:8643 Mro:8663"
          + " Multani:8673 Myanmar:8688 Nabataean:8705 Nag_Mundari:8713 Nandinagari:8719"
          + " New_Tai_Lue:8730 Newa:8741 Nko:8750 Nushu:8758 Nyiakeng_Puachue_Hmong:8770"
          + " Ogham:8782 Ol_Chiki:8787 Ol_Onal:8793 Old_Hungarian:8801 Old_Italic:8813"
          + " Old_North_Arabian:8821 Old_Permic:8827 Old_Persian:8833 Old_Sogdian:8841"
          + " Old_South_Arabian:8847 Old_Turkic:8853 Old_Uyghur:8860 Oriya:8866 Osage:8897"
          + " Osmanya:8905 Pahawh_Hmong:8913 Palmyrene:8928 Pau_Cin_Hau:8934 Phags_Pa:8941"
          + " Phoenician:8947 Proto_Cuneiform:8955 Psalter_Pahlavi:8962 Rejang:8972"
          + " Runic:8979 Samaritan:8987 Saurashtra:8995 Seal:9003 Sharada:9011 Shavian:9022"
          + " Siddham:9029 Sidetic:9038 SignWriting:9044 Sinhala:9055 Sogdian:9090"
          + " Sora_Sompeng:9096 Soyombo:9104 Sundanese:9111 Sunuwar:9120 Syloti_Nagri:9128"
          + " Syriac:9133 Tagalog:9146 Tagbanwa:9153 Tai_Le:9162 Tai_Tham:9169 Tai_Viet:9183"
          + " Tai_Yo:9192 Takri:9202 Tamil:9211 Tangsa:9256 Tangut:9265 Telugu:9283"
          + " Thaana:9312 Thai:9318 Tibetan:9326 Tifinagh:9344 Tirhuta:9354 Todhri:9363"
          + " Tolong_Siki:9370 Toto:9378 Tulu_Tigalari:9384 Ugaritic:9408 Unknown:9416"
          + " Vai:9435 Vithkuqi:9441 Wancho:9461 Warang_Citi:9470 Yezidi:9479 Yi:9489"
          + " Zanabazar_Square:9498 ";

  private static final String FOLD_CATEGORY_INDEX = " Ll:9505 Lt:9876 Lu:9905 Mn:10290 ";

  private static final String FOLD_SCRIPT_INDEX = " Common:10299 Greek:10304 Inherited:10310 ";

  /**
   * Packed range tables for all leaf categories, scripts, fold categories, and fold scripts,
   * indexed by {@code *_INDEX}. Each table is stored as little-endian base-45 VLQ integers over
   * printable ASCII ({@code [32, 126]} excluding {@code "}, {@code '}, {@code <}, {@code >}, and
   * {@code \}), encoding a count followed by delta-encoded {@code (lo, hi, stride)} triples.
   * Decoded on demand by {@link UnicodeTableUtils#lookup} (via {@code decodeRanges}).
   */
  private static final String DATA =
      "SQq,UrdDXR-pQU RR-U+SR9YRRFR?ITR4 RQT)RU*SUSZ-.-RR9VQRA,UR`=NYaA7tTF-VXL79cRoQ%S"
          + "T@@-R+)T?N)f/2rU/2rR??+R8 RKT0Uk?SRzQhSXTmQRYQRiQVSQQRVRQVRSRRTVRSQRVRRTRQVRQRRQ"
          + "VRSTRRRRRQR_SRTXQRZQRRRTRSTnQQVVRRRRQZUQQ8RUk?YRQXRSQRwRlQsSRWST]QQTTSRRR&RQ!RTb"
          + "QelQVWQR$RQ(Sz0JS|USGsVH(SYTR=SQ|HS^Ss;UARQQXT$RQQXbVfXbXbVfXbXb_UXbXbXbUSR_RSQR"
          + "SRbTURbXfSSR+^RSRRS,RSTURbTZR)R3CS#RTRSRTQZRQRRQQU]%RQRRWTRTjwTRU=?phQy_Q!WWQQRT"
          + "qQQWTRQVUQZRQVRQQRTZQ]RUTWQZRQVXQ*RRS8v|[Y`FRC!fWjU1#Rk@+Ry#WuLW[S`SWSRGFR&R;VgE"
          + "ISqH?gq@Sj.?kk)RWSc)Rk)RTTRQQVS[)Rk)Rk)Rk)Rk)Rk)Rk)Rk)Rk)Rn+RjSV)RjSV)RjSV)RjSV)"
          + "RjSVTROzQYS)RSWTRQRRQQRSgTTQQRTWQrW=4Ss4R=pcY]nUaRQNVRU+gR*SRPXR@TRROVRRT4RRYXR:"
          + "T6XR6mBVR:^PDRR2S*mR/[QUEX3RmRsQuApR^pbNPSRE[R,UKfR|QT]R(SRR#SQRN$nRFmQU!^R9S-RR"
          + "3VY=TRh@UTWRKfRg&WR3S|R=UTeRP?[ SR?PRVS{S_,4RRq*aRELR@;eT=hSGRR6j^JSRTR_RRP$YQSS"
          + "WSRM$^&R(S2RNYWJ{RG]%lQ8]=XR`4]RTQS-ZRDvlYT SqSZ;RRS*STRiRRZQRVRaSo/RORiRiQq|gKR"
          + "j`[[iSWrz@S*RXRc`Zr`YXURUgSWTRSQSXRalRSSnRgRXQUYRUgSWSRSRSR3RTTRdQRrYSSSgSWSRSUX"
          + "RcpR#RR[QWURUgSWSRSUXRoRRQQRqRbSVWSSTWRTRQRRSRRSQRW] RR(RQWSSShSaXRkQRSRUR2RRTQW"
          + "SSShSZSUXRoQRSRpRtYSSSzVRa[SbS$RV[cWiSYTRRQV=S#RSRjV@SRTRQQTSiTRQQYSReRRQT!RT6RR"
          + "3RQWSu+RU&V|{RaQUYTXRSRRWQRY^kR8SQ.XSTUWTRQQSUzSTUrSTUWTRQQSU`S-RSTU7RARa!VF_UbS"
          + "k[AR^X`cldncn^SSp(RHRR7RQsS)R`UUsTRUQ9Rfp*SoUUh}Yk4Shd)RIX!RtX4SolRf})RuIRSfo!VT"
          + "SVSRXR!jQS(!T,R$RhdWSWSWSWSWSWSWSW9jR)RYLRcRQQORZRUQ{S$Stq(SaFh7-TJSN2[S3kPSybNV"
          + "YafROSR$RQ9R:XR.SWWSSSTSh/R(Rn%RFSVXRQRR[Qlfh&Rn`!R SUUYfUSz!RSSXzaSVXRSQ$RTRSRR"
          + "RQTVRQ$RRW[aR_QUUVUVdWSW6Wt/R-9VjhY$RA1Y&YU1S TRQQYS^SUTRQRRQRRQQ2S7R#Yv4RU*RGR]"
          + ")VUSPSBUZS~UpWVUVUVUS;R]SkSdSRS`U_9RDS/cnW$R%SqleSX^wfoUuYXCVDR2Uyb(R%U(RjLWdgfX"
          + "FWVVRQQ|SRXRRQgfhdpLSdSRfgfk^kCR,R^RKSR`QSSSSnKRnWn;RXSm+R*RfgfdlcLU?R(YuCRTTREW"
          + "Qz^RrSSRtgtngRXQfKRc#Sf+Rhj)R:SRVR^Q}5Rj)Ru0RRRbtXR]Q!RnT}RQ;RcSjxRHSWTRQQSS`SZ`"
          + "!RCRXURUgSWSRSUXRcjU1RZTRRSwTRjTR}Q(RvTzS1R#RzRTR$UQ RIRT?R#R{R/RQ{mR;RQkARW,Y}3"
          + "ZXVRRQWSRSiqRQ*UXUxsRQ.RRZQxaRfh RyRcQ=RuR UQq3RYSvuR$RQnPUWSRSw}RjQUSRSqoRhQySR"
          + "}R.VQcqRQQ]Ss:VRERQ6f,[1U)?S(SpHitV&RFOR[N^#FWo0ER@^`ptERtov#R.Sf[d1ey dAR]RKTQ&"
          + "AT?Rs,U:Sl/fn&R1@X=WeRnQRVR_QT`GY=.S2S[^WY`ZJCYR=SRR7YQ}8RR&XQnv}9gl*[oVR=UQoSSS"
          + "RSWUUeRPUQVSTSRS`S2U90RTSlSRTRRSZSTTRQ_RTTSQQRSRTRRTUQRRQUTSWSTSTTRQQYSb[SSUSb62"
          + "U0%g5R3)SS/JSU#CTpH_?5S!^N7RE5S[A*U90yD=VX)fSRDRR.ETQWbXbXkR`%SQ9TLSk8UhSW8RmQVX"
          + "QViQRSQWRTRQRRQQRUTSRSSWRSRTSQRRQVRQRRQQRTRQRRSaTRTWQVYQVRRSSTnQ`RSRVRQQSTTQK^RQ"
          + "XRX_RQQRTRQRRQQaSY=RRRQRX]Q]RRSRU&R)SbQemQRWQV#RQUw4JSwTRU%rLR=)SRVQ{US-`ARQe$RQ"
          + "dXbVfXbXbViTQbX+TTjTjTjUhTB]RTWSUSVRSQT_TQQSUTfR]R1R/AS#R)SRQQRVTQQSTRRbST$RQcRQ"
          + "ZR#1aTgQy_Q!WWQXpQgSQRUQZRQVRQX[QQTSUTXQQSTRQRYQRRTwRBeRR(=[Qj.+Ry#WuNW[S`SWSRBE"
          + "R&RPWgEISqH?gqJSj0?kk)Rk)Rk*RRQRSRRRRQSSX)Rk)RRSTUXSW+RRSTSUTRSQV+Rk)Rk)Rk)Rk)Rk"
          + ")Rk1Rj7Rj7Rj7Rj7Rj8RR4|aRQVRS RTQXWQ(4SsGT;.SR+RUSbTSR,SR=SS^RURgR|=SSOSR.RQRcRQ"
          + "RR)RRR.RTRVRRRRRZ:URSRWSSSgRzQRDSTDSR?SRQQTURSRdR.RR_RR.RQR[SSSgR{RRARQR^XvRB`RI"
          + "SRGTRRT_RRRRjRRZQRUW|RUVVRZQR@@RRoFVRWQWSR3aTUSYRSVOZR?SRQeRQRRXQU7WR#R]RQQTSRES"
          + "RoYRVR0RUSTRSRR#RQWbR@XRf=JURF0pRVRNRRR%RQ`0WR&SR#RRRTRRRQRLURUR%RR~TR4SUR]R-VRR"
          + "QRRQRRQA/kRQBVR~QRYR(VRiRR/R(SSdRmR#SQRWRTRFTQR3RR=SRSTURUSeRZRRJRQRaRRSTSRTR,SQ"
          + "RbRXR1SQR_RQQSVR-VQR^TVR8SQRbRTR4SSR_R.SSRZRGVQReR7VQUSRZRRTR(TQRbTZRJR/RRGSR6UX"
          + "RQKYR_EURWVRDUQTYRTRFXRR](SRbRTRM0YQRL;T+R@URF@jR^VIZSkRqQQV;(RRA?VRGtQSSS5FsS,X"
          + "(t7S,^UG]~TRQRRQRRQQR&T[(SfsR,SQVUVURST=RRoQk#U[=SYeRiQSSYSSSUMRS@SYKRiSq7SRQYXZ"
          + "RSQVfR0RR.RYTcReRRkUR;SRTRRTRRRQRXRoRRShR;SRTQTSRZReRRgQUTR.RVRQQScRUQShR2RR1RkR"
          + "%RXR+RSS[SST`RhR0RR.RVRV[RzR-RR:SRYTcReRRn,TRWQRTRPRUWjX3URRQXhW-TR,RSQ6S_SUSR[["
          + "SueR-SQSSVSRUR&RRYSrTmRRRRVqR?aQR#|S/RR1RR1RRJSRSWcRRQZeR~QRTR=SRRs-VSYReRVQREZR"
          + "VR.RSWTRQUX^ZVR#RQ^S%RpT)SRQQTTRUGRYjR5RTURSS9SRQRRSSS=SXURFWSS^SWZRVWRHY4R r^ZR"
          + "SQ[6!TS/WR&SQp@jTFURAGoRTQY5RR;TR&^RSZRjRRUDWR)RcmRwQW&R[#SS)SRRQSURFRR7RQUURURk"
          + "RX&SR&RSSUR[RTR{RRX?[RRZR7 [Frara.}R V@WU,ARSSR[TGRSZRATRRD^QSLSU%`R1RU5Ra&T[*ST"
          + "8VR*RQ_JRRRRRZQR*STURaR1RQR?RUSXGSR]RR(RQXfTVR%SQRVRQRRVVR7TWX|R:SRXRvQVWU&TVmSQ"
          + "nRGTXUSTRhETVTRTRRQRR.VQS^RSR+RRGTXVRQRR1STRRQUTR,STRRQSSU9]YSR3]RTRT4WTURZRqQYG"
          + "RVUTcRYQUUS#S^SRIYRQQRTR6UQVSVTRHRQfUWSRSR5VVXRQRRQQVTR=RRRSTRNR7]RhR0SU]RQ#RRJ@"
          + "S^`90]]WSN6SU@SW?!RR3RQS@TR5CZRR:0SQ~Uh1gRFSStXUW1RT=WS~RLMR+RY%RcR_~US`61RWSbUW"
          + "SRSU7UR:TQVCbR1RQS=hT/]RI[RR`R]R9[QVJUW.D3c0V?R(SZO:RZOVZHYZ0dZ-VZ-VZ-VZ-VZ-VZ-V"
          + "Z-VZ-VZ-VZ.UZ-VZ&TZ2^Z&TZFIRZCRZ1_ZCVZ3XZ^Z%YZITZOVZ^Z;ItZ(pZCRZHYZ~ZITZ#dZ1 gZJ"
          + "3RZP(SZ^Z3uZCVZBSZ4WZ2^Z+aZ-VZ@bZ:UZ^e3TZFdZ:UZ5oZITZN[Z&TZ4SZMaZ$AbZ%0SZITZOVZE"
          + "iZ((jZ+ES%R-1SZFdZ0hZP[ZMwZ7CUZ`LGVSD@StUTMATRjQXnS* pZ;Ih)R7fRXOVUO&Y7S[[-ZLW5;"
          + "dS=RMXR]RRQRF0SVDbV1VSMVWAZWtY-eZK#Re@&RZ2gR5wWV^ZHYaJRR&bQ/R7Tg no=2RR!lQS(WZ1R"
          + "XS`5RZER`*CoV:6h~LSTtR)al?RT+0RX&RWERY1TU~V&XRUaU RJSY0SR1RS1TU@UX$RXIRWB`VAap!X"
          + "ZKRTPUWOVeJbeO0RR&eYDxdIwf/%eW7uh?0kejeHUj43VY/{/RSSST3T~S`F|^V-UR/!URRd2%-RR$RS"
          + "@[Q^!SR7p/SR$HRF RRC RQU2:TRR3RRZRmJeRdOUR4PkRRvgRET=@TR#XjJRR&R4RRIJRTRL{N5SR+R"
          + "qR$`TRo/$RWQ=TRqTTQPc[QKSRQ8RR;iTSQPRTQ_R1ZTTQXTQURHJ(RRHU0RXQXRbTRQ=XR&R4RSRV1Y"
          + "R4OTXRmI7TRQZRRqRSW@XREOTURVRjI7TRQZRRqRSIT7RSSSVSQRRZRRSRRl#TRUnRaR=acR1[QUJRR*"
          + "RVRRORRzRSRmRQQR/TT;UR|Q^2[S4S`4RRGVRRZ-WRAS4VRAYkR(Y!URZRRDTQ_TR7S/TUYRNUV@XR=_"
          + "QX3tRESQR)TRPWSSSARVSTM_R?ZRCVWSV&XRfW-RS9VT@SUFSRJSXiR9dRRXQWbYUTUSW[TRQQY3*TTS"
          + "R VR)TRRTQRVRRQXSRTRRRRZQTSZUTTRQQ]UShR6dS;SR*UM0oRO]S5URZ&VVLbTITRGRSTR$RRR!R0U"
          + "^rR9VT?VRrR%]R.3[QVVRgzRUTWSST`S_RQRR/TQRSSVSQRRZRRSRRl@RRRRR%ZQRDoR#R5dR8bKYRp%"
          + "^YDRR7SQVNSWOTT5vRMSQTORT4YWJURST?VT(SR9TTZR^SSMTVGUR?WRRQRR9SQTfRTR/S&]hBUS-R^4"
          + "TRKSQR,]RJVQRMWR!SQWCTSSU(UZ=ZR%SQTKRRBnR/T^HXR,kQTBLSR3G`RNVR5RQTcR-^QR&_T;`R9C"
          + "Z,;XU/LSR(eQQmHRR%R4RRJJRTRL{!4SRSDRR+RqR$`TRo/$RWQ=TRqTTQPc[QKSRQ8RR;iTSQ(RRcTS"
          + "Q_R1ZTTQXTQVRNMk=ZRnTWQXRbTRQ=XR%R4RRSUQa@RRFSQSL,RRDS(hR(hRaR5VD]RL^05SRJ%RQu(-"
          + "tRKI[IUR4TEZRWRA$YT!1%RR%,Rm+URQ*TRVZRS)iTj_[WTRQQa,VR_RR7n!KVRQQRhSlSlSlRP*URPM"
          + "ohdR=UR4}R_RRA([Qa@yRQ,XRDKRRRHOnQT+RNRRaQRESRQ!SRTBRRp$tRC]QR7@WR^ERSlS+WRxQT_R"
          + "8RQT[RZSRaRpRRRTRpQMV5RR!URoQiGRVKfRY4SXOUR6XQTUpfa3]LS~3RYqUDV(SfUV ;)RR/dSS0XR"
          + "aQRESRQJVRVQS$6TR1K$RSr_1ORRj4RRj4RRj4RRj4RRjHvn; VR.8SYNT4XRRZRQ6}RLVRRHSRR;UgR"
          + "dRR7VMhR.YGVVTRMS,ZRz3cSqRQQRUV{SQMVXSVSR[TFYR5sZ)rR!bPWsCaZdYD3RRSTSRgRQRRVQUTS"
          + "QZR[RR_SRTR.RRRYQTUTSRSRSWSpURTRQQoM]XYeUWUGRSo&Ry^=R~[?TDR~#USYS*Rb6SS8VOR}JSBV"
          + "Fh#R|R^xU#T*[VKaR#SkSORjEU)RaZR^RR]|R^RN`RYZ5RweRaQohocR`Qpfxp%XP8W4RLKg+R6xTfRT"
          + "RD^QRJ:fa,baJSR4SX SS:gRSYRlRM_Y:SbUSS^XR!RQ}C@RR/lRMhQW=&SRH$RQWYb@!eT]RC.[$LT0"
          + "VfSWBZ^hSSha.U;SBS6VfxU0R[S~R`oY.TXR^QWURSqCVMR!*R2]6ST,SXS_SR*DRR?5RFVR bQ|Y+Sj"
          + "`U`S`Sv!R=T6Snl}YY`RnVJW;V[+bUbW^WKUY]YmY,RbZ^yboU]YRFS@Xb_U^W;RTRSQbS^W][-TS!Sf"
          + "QRK&YQRM&YQV6RRHSK9VR +RQZ@RR!RGNTQTE@ESBRYZYRT4:;RlU`YhR4MHRN^#R.9RUSVS_SSSqSZh"
          + "kS3SSs;T#RB[s[ARSnP-2RO[U*T5RaPUUSPS$LTpPSVSwSa-3-RTSlSRTRRSZSTTRQ_RTTSQQRSRTRRT"
          + "UQRRQUTSWSTSTTRQQYSb[SSUSb0SRT$0RwS,R3$3RUSK88R*RWWS+IWCRS%RSI&|NR.H$R@^S E!SoUV"
          + "SE X(RbTa%4STSXURUgSWTRSQSUYURUTcRTRRQQTUj?F:RRS3C#SjUjU/H=RYS~S_fnT)sR8A]|PUqTF"
          + "F9RDRYudQR&&[BVSI;WmURR:KVeT;#V+`Lj:R2)6RaR=36R$RSE!7R(RhQS(!:R)RScU,P|+Rd_UZUTT"
          + "/OULRUV&/xFRR+C9RmGTQ5R)RV)R!RS`SU#RRpOex[UUe*VRY_RQ1nRVoRS6RR6TOhRJSRR;m dTM^RE"
          + "sQR)TR!ZRTR/mmRWQSSVSSVR)cQ[UMRS[W[Sarv@SwSSUVSlSbIRSYG`~[|?f3]N_U#TFh$SUT?cfTRQ"
          + "QipXYT#URXRPRRR-TQ`5RweR#RQ3R3RGR&SRNRQCTP8W4R@8hs:US1XZK[R:T=cR_RR61[RR?UQY~tSd"
          + "ST;WRQQp)RV)R[gR~RR4RQVSWfU7]SY~WY;T^.S~([l*N!RTFKT?VWBZ^hSSbrAT;SBS6VfxU2RWbbR`"
          + "oYHR;T[UvFSejejMRdj WKRS;RSRVRRRRRQSS]TRQQVS5RSTUXSWSmSTSUTRSQVS;XS7WU%R(tn)3U8R"
          + "3T1R3q}Y+Sj`U`S`SvfKT6SkSRl}YY`RnVJWLgUbW^WKUY]YmY,RbZ^yboU]YRnYER@Xb_U^W;RTRSQb"
          + "S^W][-TS.S1E.cRoQ%ST*~_9-[;S[WUHH?R7f:U*XjNR/X/RVEE7RVVRQQ|SRXRRRKECR*SZ9 RNSUET"
          + "-LV[(XRBR@(Uq*4p&S*(hR3(.R2R7RQR,E6RFRV4.SGRY`Uk1/zq$In[Y)#=RWVRRQWSRSoSRU]dZRGG"
          + ";R0RVE-8S2S[^WY`ZUTSJJCRAjfFORR?P6RyR1E9RhvH:U?RSTUWTRQQSUzSTUrSTUWTRQQSU`S-RSTU"
          + "7RUqWkB:WhdWSWSWSWSWSWSWSWE@qVUVUVdWSW-$GRWSTSRS`T7$9RwWnbRY)+UwTRUU|ST;MS|USL%U"
          + "wTRUW@&]&S6(6SWSbUWSRSURP96Rl`L9:RTSXURUgSWSRSUUYURUSVRV[WUWWUs&yTSSUTTRTTRQQRTR"
          + "QQdS3Rna(2WU,SUYUFTR%XQfUVUwUVUXTTQQoU)RS`S_UVSdUSSY(_R57cHCgERuR31lQ9R?6TR`9ASS"
          + "SYSSSgSWSRSUUZSSSSVR`QSU]`WWN(?RVSRSvSRSV`ZbI9SSSVYRUgSWSRSRSRVRQQTYRUSXRWQSTRWQ"
          + "aR2-PR.Rf$F]kSORjEU&SRQ&RYnTJ|7-TJS72[@8h&YU1S;=oRjWH4v0%g5R3)SS/JSU#CTpH_?5S!^N"
          + "7RE5S[A*U`5/UBV3@XR5]$S!VpLSp=#pn=n-9VjhY$R!![pWVUVUVUSS@ 9RybZR&JVfTCO7RdSR[UZ1"
          + "4R-R^lYV1P2RkSUTRQRRQRRQQYW!+^LR^S N(S2WXR_/RSK1bQS=H7RgSYo(t7S0^R%f[*RR1bQS73U5"
          + "R/gSS^SWZRVWRHY4R/iR@Yr+JTTFURNM(Rar_2}R V$(UR)EiQ~Uh1gRFSStXUW1RTCXR)99c0VS(?8R"
          + "d[XSD;8RgUXT:J|DRUZYRS2@,S/fn&RS6L9R7RfQ_,)T^SSShSZSUUYSSST`R[SSTUZSSa//^PRUSB[a"
          + "-Z!RSNRC=(RZS~(=~TSWSRTR2WQRSUPRR_QTT5;?RbSzWnSJD| RSQY8-8RTSR[XSSSnUSYZ`YTH $SR"
          + "*5TQ9[?RQU3NV$SUZ^Z?gqS9.:RcS!RS16:R/R[ZRE1#S.R]!BTRTRQQTSiTRQQgUUTRQQVSZUTwLSk^"
          + "k&SR`[hSpSOZERU!?Ww^$R[T[^S:RLSBV5bR^ra(WR_Rltz1ESq/ q-SWIRZR_Q_.v|SYSTUR1&fWB!R"
          + "k^kB#SVS{S_$5+RKSnW4SwU[T=$X,RW`WSV60WpS]Y]ZRSQ[TP,7RLWdgfXXDD5R]SkSdSRS`U_9RDSS"
          + "+B{#RM qQR)26RnS:!8Rk[QRC%:RxR :?RjXM.T^SSS&RSSSVYaUkSK$SmUQS!68RxY]T.M=RqUgS_XB"
          + "#?RWSRS}XRQRRQQXbZR&?#S ST*+}hNY RUZS23ES2UUaT,)8RiYeU RRH&8RqTAG#SARY-R`bS!/;R9"
          + "RhZW$$WRVRQQd^OR`|@(5R^T?=!SpSZYRV+4:RWTRQQSS`S[U##U:TAExp0Uq23meS5K7RpbYR%=DS{T"
          + ".+=RXU RU[U(6W}Yk^[WRS.G:R!SSUS*OR/RUSSB $SRM.YQFYUD?CS~W_UZYRR CVnR()X#RS7IDS|Y"
          + "QTNK8R&Rl&R`VSJ76RudSR*38RqR4;6R|SO@6RuY_R399RyRF18RqR-F8R?RR2@9Rk`+GSSSXURUgSWS"
          + "RSUUYURUS[UYRSUUcS#M6RuYuSMJ6RoUZV(G!S:RfZSWSf[dR J7RqR$8=R-RR0:|,RS& 8RmWQR)-AR"
          + "@TT;@8Rc`TjWSPF|uhQS5DVARW[S!!S RU`S)?|:Rb]RDF7VD=VSI(:R&S%4SXRGH6R#RS1);R*RUwRO"
          + "#8RkT01AS7`pUS`_A4TSScWiSYTRRQVXRTQUTRQQW^ZUS1D6ReR9;9R{S P9Rj`ZR%3=RIRSLNW4R3]X"
          + "S6E=RsnZR77|~UAFR_S0RUS%^[SCHVgdQTOLV^SSSRS 4WoUUV-?W3RSnU[^Z^_SM%}7R$RUT($ESpSg"
          + "bRSD4;R.R^ZcNLSRSVWSSTWRTRQRRSRRSQRW]YUWSSTVRVnfAD:R%RlQSE@!SERSZU@ $SRpQ;4TFhr,"
          + "U:S_:!T^SSShSaUYSSST`RSSSRUTUZ`YR1LR%RS1:T.R[mXBGT=RSuYxSuS`SWYRT(5],R`RnQSOL:R="
          + "RbZR(*7R(RS8,?R}YZR8 DSpZ=A:RZTRRSwSZTRRSTSZSRbRS:?6RoSQT??+RD)U?N)f/2rU/2rR1D{A"
          + "WY=%7R[S`SWSRS[S`SWSRS@#DS.R[QSLN;RIRjQTC39R{SSURS66zKkW+RR:/=R=RJSLSk8UhSW8RiQX"
          + "SQVXQViQRSQWRTRQRRQQRUTSRSSWRSRTSQRRQVRQRRQQRTRQRRS`RSRSRTXQVYQURTRQQRTnQ`RSRVRQ"
          + "QSTTQO[R{TRScRVSSTRQRRQQaSY=RRXT[Q]RRSRU&R)SbQemQRWQV#RQUw4JSwTRU%rLR=)SRVQ{US-`"
          + "ARQe$RQdXbVfXbXbViTQbX$RXbXbXbUhUhTjUhU,_RSRRV=TR@0RQ!R)SRQQRVTQQSTRRbST$RQcRQZR"
          + "#1aTgQy_Q!WWQXpQgSQRUQZRQVRQX[QQTSUTXQQSTRQRYQRRTwRBeRR(=[Qj.+Ry#WuNW[S`SWSRBER&"
          + "RPWgEISqH?gqJSj16nRWTRRXRgTSQXWQ(4SsZ&fRQRRQRRQ@RRQ*7XXbXbXiR`%SQJS0Uk?SRzQhSXTi"
          + "QXSQVXQVhQVSQQRVRQVRS]RRWSVRRTRQVRTVRSTRRXRQ[RSRSRTXQRZQURTRSTdQXYQcRRRRQZUQQUSR"
          + "TRQRRSRRQQSSUVRQRRRTRTRRRSRWV]RZRRBTNRRQXRSQR#STSoSRWST]QQTTSR0S#RTbQelQVWQR$RQ*"
          + "Sw4JS|USGsVH(SYTR.VXRa%VARQ]RUT!RQQXbVfXbXbViTQbXb_,SRkRbRR_RRS!bR)R3CS#RTRSRTQ_"
          + "RRg%RQcRQZR]QvTRU=?phQy_Q!WWQXpQgRQVUQZRTSRVZQiXQZRQVXQ*RRMdRRV-RFR%&gk@+Ry#WuLW"
          + "[S`SWSRGFR&R;VgEISqH?gq@Sj*5nRWTRRXRgTSQXWQ}R/+RQrSOzRpF$XQR%{RpR$YR:`SOzRpF$XQ";

  private UnicodeTables() {}

  static int[] category(String name) {
    int[] table = UnicodeTableUtils.lookup(categories, DATA, CATEGORY_INDEX, name);
    if (table != null) {
      return table;
    }
    String subcats = containerSubcategories(name);
    if (subcats == null) {
      return null;
    }
    return UnicodeTableUtils.mergeAndCache(categories, DATA, CATEGORY_INDEX, name, subcats);
  }

  static int[] script(String name) {
    return UnicodeTableUtils.lookup(scripts, DATA, SCRIPT_INDEX, name);
  }

  static int[] foldScript(String name) {
    return UnicodeTableUtils.lookup(foldScript, DATA, FOLD_SCRIPT_INDEX, name);
  }

  static int[] foldCategory(String name) {
    return UnicodeTableUtils.lookup(foldCategories, DATA, FOLD_CATEGORY_INDEX, name);
  }

  private static String containerSubcategories(String name) {
    if (name.length() != 1) {
      return null;
    }
    switch (name.charAt(0)) {
      case 'C':
        return "CcCfCoCs";
      case 'L':
        return "LlLmLoLtLu";
      case 'M':
        return "McMeMn";
      case 'N':
        return "NdNlNo";
      case 'P':
        return "PcPdPePfPiPoPs";
      case 'S':
        return "ScSkSmSo";
      case 'Z':
        return "ZlZpZs";
      default:
        return null;
    }
  }

  static final class CaseOrbit {
    static final int MIN_FOLD = 0x0041;

    static final int MAX_FOLD = 0x1E943;

    /**
     * Packed Unicode simple case-folding orbit ranges used to initialize {@link #FOLD_RANGES}. Uses
     * the same base-45 VLQ encoding as {@link UnicodeTables#DATA}, storing delta-encoded {@code
     * (lo, hi, delta)} triples with zigzag-encoded signed deltas. Decoded by {@link
     * UnicodeTableUtils#decodeFoldRanges}.
     */
    private static final String DATA =
        "DY6Rk5RWZ4RQQ=.YQW4RQQM]QW4R/RQ!s[h5RRW5RQQ69XQU4RQQ+)YQb4RRW4RQQ3VQ#RQSVQRaQR R"
            + "QQQ2VQVQQQ0_QQBYQQ1ZQTQQQ)ZQRQQR&ZQRQRQ9TQQPYQQ!ZQRQQQ&ZQQ+ZQQ0UQQ3ZQQ/ZQRQQQ-XQ"
            + "Q?!|QQ3ZQQ7ZQQGVQQ9ZQVQQQCZQRQQQCZSRQQQCZQRQQRAZQTQQQEZQRQSRQRQ8SURSQQTQRSQQTQRS"
            + "QQTQaQQQ8TQcQRRSQQTQRQQQ/UQQ7SQyQQQFVRcQWQGA[QRQQQ,XQQAA[QRBB[QRQQQAYQQ$TQQ)TQZQ"
            + "QQ-A[QQ&A[QQ+A[QQ0ZQQ(ZRR%ZRQOYRQ ZQQJG{TQ%ZQQBG{RQ*ZQQMH{QQ&F{QQ2G{RQ.ZQQ2ZQQ2G"
            + "{QQ7?[QQ,G{SQ2ZRQE?[QQ6ZSQ8ZRQKH{UQKH{QQF=[SQBZRQ0G{QQBZTQ+F{QQBZQQ#TQR@ZQQ(TVQD"
            + "Z[Q.E{QQ(E{CTQET|TQSRQTSGVRQ)VWQCRRSARRQJSRRHSQQ;(XQb5RRQ3RQX5RQQBRQS@RQQJ&XQQ4R"
            + "QQ1RQR4RQQJSQR4RQQ&RQQH$XQQ4SQQ4RQQ5tQS4RQQ~QQ(SQQSQS4RQQpQR4RQQ%5XQR4RQQISQRGSQ"
            + "QbQQESQQ;RTQ$SQQ3SQQaQiQQQHTQQ:TQQ`QQ(VQQ$UQQ-URRQQQ_QRQRSFVQa;TQq5RQR4RQQ:(WQQ4"
            + "RQQ8(WQY4RQQ%(WQR4RQR (WQW4RQQE&WQU4RQa:TQRQQQSQQB%WQoQY*RQQQpQ_QQQoQ&SQRw(S[w&S"
            + "(4RwJ)XRQJ)XVQJ)XS|COSSSCOSN`FR/3xQVbSVa4$RQN)WQQL)WQQ8)WQQ4)WQQSQQ6)WQQ()WQQC%W"
            + "QQ3ItQRQV|BOSSSBOS&UQ0LtTQ9FTbQ@Nt9S&SQQQSQQ=SQ(RQVQ?SSQ,99SR&SQQXbQXaQVbSVaSXbQ"
            + "XaQXbQXaQVbSVaTQbRQbRQbRQbRQaRQaRQaRQaQXbQXaQR/TQTITQR6UQRCVQRPUQR?VSXbQXaQXbQXa"
            + "QXbQXaQRbRQdURaQR.TQQcRQN*XUQdUTHTQQcTRbRQ:(XURaQR5UURbRQI&XRQ`SRaQROUQQ_WQdURBV"
            + "QR=VQQc?WQ86XTQP/YQQ?*YWQ-RmQ,RcarQaqTRQ)dk)RQk(R0z#R(SQ#R&SQRQQQ6?[QQ8FTQQE=[QQ"
            + "FA[QQ@A[QVQQQ%A[QQD?[QQ,A[QQ*A[RRQRRQXRAB[Q+SQXTQTRQ^wI)XRQI)XVQI)XF/aZQQQSQQ4It"
            + "QsQdmQPS_QS2RQZTQQQ/LtQZQTRQQQ%F{STQQQ(SReQQQ1G{QQIG{QQAG{QQ+G{QQ1G{RQ&E{QQ*F{QQ"
            + "-E{QQ-{QaQQQ&SQQ/G{QQ?NtQTQQQLH{QaQQQ=!|QQJH{UQJH{dRQNdR7RWQ,{jR6RSFR.3xO [RQ1ik"
            + "5RWk4R5lyGRQyFR(SuGRUuFR=S[ERR`ERRWERRRERR[DRR`DRRWDRRRDR7x&RJS_&RIS$Sg5R[g4R)4R"
            + "q5RQq4RCG[q5RQq4Rrj+RSj*R;+`RQWTQRRQSRQgXQS_QgQA!CS;*Rs9RQs8R";

    static final int[] FOLD_RANGES = UnicodeTableUtils.decodeFoldRanges(DATA);

    private CaseOrbit() {}
  }
}
