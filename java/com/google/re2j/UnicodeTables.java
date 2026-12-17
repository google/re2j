/*
 * Copyright (c) 2026 The Go Authors. All rights reserved.
 *
 * Use of this source code is governed by a BSD-style
 * license that can be found in the LICENSE file.
 */
// Generated at 2026-12-17T00:51:26.907459Z by Java 25.0.4.1 using Unicode version 18.0.0.0.
// Do not change this file, your edits will be lost. Instead change UnicodeTablesGenerator.java.
package com.google.re2j;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

final class UnicodeTables {
  private static final ConcurrentMap<String, int[]> categories = new ConcurrentHashMap<>();

  private static final ConcurrentMap<String, int[]> scripts = new ConcurrentHashMap<>();

  private static final ConcurrentMap<String, int[]> foldScript = new ConcurrentHashMap<>();

  private static final ConcurrentMap<String, int[]> foldCategories = new ConcurrentHashMap<>();

  private static final String CATEGORY_INDEX =
      "Cc:0 Cf:6 Co:80 Cs:99 Ll:107 Lm:599 Lo:823 Lt:2201 Lu:2224 Mc:2680 Me:3179 Mn:3198 Nd:4125"
          + " Nl:4351 No:4402 Pc:4622 Pd:4643 Pe:4698 Pf:4797 Pi:4818 Po:4841 Ps:5373 Sc:5480"
          + " Sk:5547 Sm:5635 So:5816 Zl:6321 Zp:6326 Zs:6331 ";

  private static final String SCRIPT_INDEX =
      "Adlam:6355 Ahom:6366 Anatolian_Hieroglyphs:6376 Arabic:6383 Armenian:6509 Avestan:6522"
          + " Balinese:6531 Bamum:6540 Bassa_Vah:6552 Batak:6560 Bengali:6568 Beria_Erfe:6607"
          + " Bhaiksuki:6615 Bopomofo:6627 Brahmi:6638 Braille:6649 Buginese:6655 Buhid:6662"
          + " Canadian_Aboriginal:6667 Carian:6682 Caucasian_Albanian:6689 Chakma:6698 Cham:6707"
          + " Cherokee:6719 Chorasmian:6732 Common:6738 Coptic:7219 Cuneiform:7230 Cypriot:7248"
          + " Cypro_Minoan:7264 Cyrillic:7271 Deseret:7311 Devanagari:7318 Dives_Akuru:7336"
          + " Dogra:7357 Duployan:7364 Egyptian_Hieroglyphs:7379 Elbasan:7390 Elymaic:7396"
          + " Ethiopic:7402 Garay:7489 Georgian:7499 Glagolitic:7524 Gothic:7543 Grantha:7549"
          + " Greek:7582 Gujarati:7675 Gunjala_Gondi:7707 Gurmukhi:7723 Gurung_Khema:7761 Han:7768"
          + " Hangul:7849 Hanifi_Rohingya:7895 Hanunoo:7903 Hatran:7908 Hebrew:7918 Hiragana:7946"
          + " Imperial_Aramaic:7970 Inherited:7978 Inscriptional_Pahlavi:8075"
          + " Inscriptional_Parthian:8083 Javanese:8091 Jurchen:8101 Kaithi:8111 Kannada:8120"
          + " Katakana:8149 Kawi:8196 Kayah_Li:8206 Kharoshthi:8214 Khitan_Small_Script:8234"
          + " Khmer:8249 Khojki:8262 Khudawadi:8271 Kirat_Rai:8280 Lao:8287 Latin:8315 Lepcha:8424"
          + " Limbu:8434 Linear_A:8448 Linear_B:8459 Lisu:8479 Lycian:8489 Lydian:8495"
          + " Mahajani:8503 Makasar:8509 Malayalam:8515 Mandaic:8533 Manichaean:8540 Marchen:8548"
          + " Masaram_Gondi:8558 Medefaidrin:8578 Meetei_Mayek:8585 Mende_Kikakui:8596"
          + " Meroitic_Cursive:8605 Meroitic_Hieroglyphs:8616 Miao:8622 Modi:8634 Mongolian:8643"
          + " Mro:8663 Multani:8673 Myanmar:8688 Nabataean:8705 Nag_Mundari:8713 Nandinagari:8719"
          + " New_Tai_Lue:8730 Newa:8741 Nko:8750 Nushu:8758 Nyiakeng_Puachue_Hmong:8770 Ogham:8782"
          + " Ol_Chiki:8787 Ol_Onal:8793 Old_Hungarian:8801 Old_Italic:8813 Old_North_Arabian:8821"
          + " Old_Permic:8827 Old_Persian:8833 Old_Sogdian:8841 Old_South_Arabian:8847"
          + " Old_Turkic:8853 Old_Uyghur:8860 Oriya:8866 Osage:8897 Osmanya:8905 Pahawh_Hmong:8913"
          + " Palmyrene:8928 Pau_Cin_Hau:8934 Phags_Pa:8941 Phoenician:8947 Proto_Cuneiform:8955"
          + " Psalter_Pahlavi:8962 Rejang:8972 Runic:8979 Samaritan:8987 Saurashtra:8995 Seal:9003"
          + " Sharada:9011 Shavian:9022 Siddham:9029 Sidetic:9038 SignWriting:9044 Sinhala:9055"
          + " Sogdian:9090 Sora_Sompeng:9096 Soyombo:9104 Sundanese:9111 Sunuwar:9120"
          + " Syloti_Nagri:9128 Syriac:9133 Tagalog:9146 Tagbanwa:9153 Tai_Le:9162 Tai_Tham:9169"
          + " Tai_Viet:9183 Tai_Yo:9192 Takri:9202 Tamil:9211 Tangsa:9256 Tangut:9265 Telugu:9283"
          + " Thaana:9312 Thai:9318 Tibetan:9326 Tifinagh:9344 Tirhuta:9354 Todhri:9363"
          + " Tolong_Siki:9370 Toto:9378 Tulu_Tigalari:9384 Ugaritic:9408 Unknown:9416 Vai:9435"
          + " Vithkuqi:9441 Wancho:9461 Warang_Citi:9470 Yezidi:9479 Yi:9489 Zanabazar_Square:9498"
          + " ";

  private static final String FOLD_CATEGORY_INDEX = "Ll:9505 Lt:9876 Lu:9905 Mn:10290 ";

  private static final String FOLD_SCRIPT_INDEX = "Common:10299 Greek:10304 Inherited:10310 ";

  private static final String DATA =
      "# C[%D4r)!]B %Q!!]%Z#!i*!!t!mw$!dQ! $X!%Y#%#+]^]!!i& !o[%!0l|*1ogF$t]&)zgi3!A"
          + " U#$nn]!ZX$m|X6_bD%_bD!mmZ!hQ!y$`%;m#!L 8#)$? !* !9 &#  !&! &!#!!$&!# !&!!$! &! !!"
          + " &!#$!!!!! !/#!$) !+ !!!$!#$@  &&!!!! +%  h!%;m*! )!# !I!= E#!(#$-  $$#!!!V! R!$2 5="
          + " &( !T! W#L`x#N%#uE&vW#*$!l# Nv#.#Ek%o!  )$T!  )2&6)2)2&6)2)2/%)2)2)2%#!/!#"
          + " !#!2$%!2)6##!Z.!#!!#[!#$%!2$+!X!cq#S!$!#!$ +! !!  %-U! !!($!$:I$!%lmB8 K/ R((  !$C "
          + " ($! &% +! &!  !$+ -!%$( +! &)"
          + " Y!!#hHN,*0t!qR6(:%aS!;nZ!KS(Gz(,#0#(#!ut!V!k&7sw#Cvm7Cn#:^m;;X!(#3X!;X!$$! "
          + " &#,X!;X!;X!;X!;X!;X!;X!;X!;X!@Z!:#&X!:#&X!:#&X!:#&X!:#&$!}L *#X!#($! !!  !#7$$  !$("
          + " D(ld#Ed!lB3*-@%1! |&!%Z7!Y#!~)!n$!!}&!!$d!!*)!j$f)!f?p&!j.~r!!b#Y?!_, %s)c!?!E"
          + " GoB!.B2|~#!s,![%y6!N $-!W#!!S# !|T@!t?"
          + " %R.!i#]!!c&*l$!8n%$(!y6!7V(!c#N!l%$5!~m,Q#!m~!&#M#/[d!!CY1!sz!nk5$l8#u!!f:.x#!$!/!!~T*"
          + " ##(#!{T.V!W#b!|*(xM!u-U= h-l)!0d-!$ #]+!rH=*$Q#C#+k!!#Y#$!9!!+ !&!1#A_!}!9!9"
          + " CN7y!:0,,9#(DLn#Y!)!30+D0*)%!%7#($!# #)!1=!##@!7!) %*!%7#(#!#!#!c!$$!4"
          + " !D*###7#(#!#%)!3B!S!!, (%!%7#(#!#%)!A!!  !C!2#&(##$(!$! !!#!!# !(-Q!!W! (###8#1)!;"
          + " !#!%!b!!$ (###8#+#%)!A !#!B!F*###L&!1,#2#T!&,3(9#*$!! &l#S!#!:&n#!$!  $#9$!  *#!5!!"
          + " $R!$f!!c! (#GZ!%V&NM!1 %*$)!#!!( !*.;!h# ^)#$%($!  #%L#$%D#$%($! "
          + " #%0#]!#$%g!o!1R&t/%2#;,o!.)03=4@3@.##BW!v!!g! E#X!0%%E$!%"
          + " i!6BY#A%%8O*;d#84X!w)R!F)d#A=!6OX!Gw!#6AR&$#&#!)!R:"
          + " #WR$[!T!84(#(#(#(#(#(#(#(i:!X!*z!3!  }!+!% M#T#FCW#1t8g]$x#|b,#c;~#K2|&*16!}#!T!"
          + " i!j)!^#((###$#8_!W!@U!t#&)! !!, =68V!@0R!Q#%%*6%#LR!##)L1#&)!# T!$!#!!! $&! T!!(,1!/"
          + " %%&%&4(#(f(F_!]i&:8*T!oa*V*%a#Q$!  *#.#%$! !! !! "
          + " b#g!S*Hd!%Y!u!-X&%#~#p%+#P%B(&%&%&%#k!-#;#4#!#0%/i!r#_3@(T!U#C=5#).I6A%G*)q&r!b%K2W!U%W!:z(476)t(&&!"
          + "  N#!)!! 7684Bz#4#!676;.;q![!.!y#!0 ####@y!@(@k!)#?Z!Y!6764=3z%m!W*Gq!$$!s("
          + " L.!D##!F7F@7!) 6y!3S#6Z!8:X!j#!&!. Oe!:X!G`!!!2F)!- R!@$O! k!3#:J!v#($! "
          + " ##0#+0R!q!)%!%7#(#!#%)!3:%a!+$!!#I$!:$!O W!H$L#a!S!L!$!T% Q!w!$m!S!M!_! M?!k!"
          + " ;o!([*Oc+)&!! (#!#9C! Y%)%JE! ^!!+ J1!68Q!K!3 l!G!Q% Cc!*#HG!T! @~%(#!#IO!: %#!#CA!8"
          + " K#!O!^& 3C!  -#Ej&!s! f6[,a%Xm#W#Bv9F&V!t}!,|.St(A`s!n.0BFs!FAHS!^#6,4a5KQ4o!-!y$"
          + " Vo$m!E[%j#=_6@V!an)l(5!@ !&!/ $0u*l^#b#,.(*0+xq*!l#!!g* Oh!!V) @HOi7=Y,A&!l%"
          + " A###!#(%%5!~% &#$#!#0#b%i`!$#=#!$!!#+#$$! /!$$#  !#!$!!$% !! %$#(#$#$$! "
          + " *#2,##%#2fb%`U7e!cX##_x#%Sq$Bv/me#R.|g!se#,oY%i`Krl&)X6#!r!!^s$ (2)2);!0U#"
          + " i$z#;h%8#(h!? &) &9 !# (!$! !!  !%$#!##(!#!$# !! &! !!  !$! !!#1$!$( &* &!!##$@"
          + " 0!#!&!  #$$ y.! )!)/!  !$! !!  1#*l!!! !)- -!!#!%V!X#2 5? !( &S! %Idx#I$!%UDz!lX#!&"
          + " M%#]0o! 5T! 4)2&6)2)2&9$ 2)Z$$:$:$:%8$p-!$(#%#&!# $/$  #%$6!-!a!_o#S!X#!  !&$ "
          + " #$!!2#$T! 3! +!Sa1$7 K/ R(( )B 7# !% +! &! ),  $#%$)  #$! !* !!$I!p5!!Wl,"
          + " :^Z!KS(G|(,#0#(#!ps!V!~(7sw#Cvm7Cx#:`m;;X!;X!;Y!! !#!!!! ##)X!;X!!#$%)#(Z!!#$#%$!#"
          + " &Z!;X!;X!;X!;X!;X!;a!:g!:g!:g!:g!:h!!dN1! &!#Q!$ )("
          + " Wd#Eu$k^#!Z!%#2$#![#!l##.!%!7!Nl##}#!^! !3! !!X!!!^!$!&!!!!!+j%!#!(###7!L !r#$r#!m#! "
          + " $%!#!4!^!!/!!^! !,###7!M!!o! !.)H!p0!w#!u$!!$/!!!!:!!+ !%(N!%&&!+ !nn!!At&!("
          + " (#!c1$%#*!#&}+!m#! 5! !!) %g(!S!-!  $#!s#!A*!&!`!%#$!#!!S! (2!n)!6lx%!t`B!&!|!!!U!"
          + " 0`(!V#!S!!!$!!! !z%!%!U!!P$!d#%!-!]&!! !! !! o_;! p&!P !*!W&!9!!_!W##4!?!S# !(!$!t$"
          + " !c!!l#!#$%!%#5!+!!x! !1!!#$#!$![# !2!)!a# !/!  #&!]& !.$&!h# !2!$!d##!/!^##!+!u&"
          + " !5!g& %#!+!!$!W$ !2$+!x!_!!u#!f%)! y*!/s%!(&!r% $*!$!t)!!-W#!2!$!{`*"
          + " !zk$Z!n%!tn:!.&w+#;!C  &kW!!om&!uF ###etE#[)WFg#[.%u-P$! !! !!  !V$,W#6E![#"
          + " &%&%!#$l!!A ;S%,l#*5!9 ##*###%{!#n#*y!9#Cg#! *)+!# &6!`!!^!*$3!5!!;%!k#!$!!$!!!"
          + " !)!A!!#8!k#!$ $#!+!5!!7 %$!^!&!  #3!%"
          + " #8!b!!a!;!U!)!Z!##,##$0!8!`!!^!&!&,!L!]!!j#!*$3!5!!@[$!( !$!~!%(:)c%!! )8(]$![!#"
          + " f#/#%#!,,#G5!]# ##&#!%!V!!*#D$?!!!!&C!m1 !SN#_!!a!!a!!x#!#(3!! +5!P !$!l#!!E]&#*!5!&"
          + " !s+!&!^!#($! %).+&!S! .#U!B$X#!  $$!%u!*:!e!$%!##i#! !!###l#)%!t(##.#(+!&(!v*d!QD.+!#"
          + " ,fR$#_(!V# Bn:$t%!ouA!$ *e!!k$!V.!#+!:!!%r(!X!3?!I (V!,S##X#!! #%!t!!g!"
          + " %%!%!;!)V#!V!##%!,!$!M!!)m,!!+!gQ,tD1D1^O!Q&n(%[o!##!,$u!#+!o$!!r."
          + " #z#%U0!a!%e!1V$,Y#$h&!Y! /x!!!!!+ !Y#$%!1!a! !m!%#)u#!-!!W! )6$&!U# !&!"
          + " !!&&!g$()N!j#!)!H &(%V$&?# @!u$)%#$!8s$&$!$!! !!^& #.!#!Z!!u$)&! !!a#$!! %$![#$!!"
          + " ##%i-*#!c-!$!$d($%!+!C *u!&%$3!* %%#S#.#!w*!  !$!f% &#&$!v! 6%(#!#!e&&)! !! "
          + " &$!l!!!#$!|!g-!8!`#%-! S!!xn#.0i`--(#|f#%n#(mR!!c! #n$!eq+!!j`#"
          + " P%8a7!t##F)%(a!$l(#P!z{!Z!*U!3!/P%#0fa!(#2%(#!#%g%!j$ &q2!a! #l8$_-!w,!!0!-!i,"
          + " &x%(^rc3`&m!W#+}j!+}&+v*+"
          + "`4+]&+]&+]&+]&+]&+]&+]&+]&+]&+^%+]&+V$+b.+V$+tw!+q!+a/+q&+c)+.+U*+w$+}&+.+kwF+WB+q!+v*+P+w"
          + "$+S4+aQ7+xc!+~W#+.+cG+q&+p#+d(+b.+Z1+]&+n2+j%+.5c$+t4+j%+eA+w$+|,+V$+d#+{1+To2+U`#+w$+}&+s9+WW:+Zs#U!]a#+t4+`8+~,+{I+gq%+0zu&#rn#F%${o$!:"
          + " )@#YQB+kw8X!g6!)}&%}V*g#,,]+z(ek4#l!{)!-!!"
          + " !t`#&r2&a&#{&(o+(F*]5+yS!5nV!+b7!eI(&.+v*1x!!V2 _!g$7Q@Alb!!R="
          + " #W(+a!)#0e!+s!0YqA&jf8Pz#$"
          + "F!X1=m!$Z`!)V!(s!*a$%P&V)!%1%Q!x#*`#!a!#a$%n%)T!)w!(p0&o1BR)+y!$~%(}&5x25}`!!V5*rJ4wI6_U5(gG8m`;5:5v%:dc&*_M_!###$c$P#0tN.&]%!_R%!!4bU]!!T!#n,"
          + " .R#!gB_#!Tv!tQ!!qQ!"
          + " %bj$!!c!!+!?x5!4}%!d~;!!H7!s$ln$!S):x!!V!d!!wx!$!zM|e#!Z!C!T0$!A_T!( l$!C$$ ~3, y#!"
          + " h!!k9$# ~!$ /!a+$$ )$ %!vxW!!v%`!) )!2$! l)!V!d!#!&a*!d}$)!?wg$!"
          + " +!!C!#(n)!s}$%!&!:wg$! +!!C!#w$g!###&# !!+!!#!!=S$!%@!1!l13!a, %x!!Y!&!!}!!L!#!?! "
          + " !_$$k%!N .b,#d#0d!!u&!!+](!o#d&!o*;!W*R%!+!!r$ /$!g#_$%*!|%&n)!l/ )cF!s#"
          + " !X$!~(###o!&#${/!m+!q&(#&V)!6(]!#i&$n#%t#!x#)9!i4!!) (2*%$%#(,$!  *cY$$#!Q&!X$!!$"
          + " !&!! )#!$!!!!+ $#+%$$! "
          + " -%#8!f4#k#!Y%{`A!}-#e%!+V&&z2$w$!u!#$!T!!!R!`%.D!i&$m&!D!U-!^c, &&!7L!%$(##$0#/! !!_$"
          + " !##&# !!+!!#!!=n!!!!!U+ !rA!S!e4!h2y*!BU.*r!!g# &|#(}$$eH!{#"
          + " $}!$d*(x%!#$m&$W#!i$$+!.##{$&u%!m(!! !!i# $6!$!_#V-8p%#]!.d$!y# ![-!x& !{(!R#"
          + " (q$##%W%+l+!U# $y!!p@!_$.v)![; $pz#!cu0!|&!e! $3!]. !V/$k0!iq+[k)%_z#!W5 "
          + " ?v!!U!d!!xx!$!zMRd#!#r!!Z!C!T0$!A_T!( l$!C$$ ~3, y#! h!!k9$# W!!3$# /!a+$$ )$"
          + " &!|{;l+!@$( )!2$! l)!U!d!!#% 1n!!t# #z[!!r#W8!W8!1!e&r-!z.`e#!xU!"
          + " GW]F!yw,w%!d$s+!(!oT*$RaU!!U[!?Z%! Y$!&+!#X9$:/,($!  1[&!/!!g@Ry&! "
          + " !8#=#=#=!~Y%!~{A84!l%!dO!/!!oW, 1nK! [)!ry!!!v}@ $Z!|!!1 !s#! R#!$p!!BTF!q-"
          + " !gn(!.s!#=#Z(!J $/!h! $,!+#!1!B!!!$!B {&e!!R%!A 9u!&y6!*d#)}%!f)"
          + " $%B61c-z#Pc!*C%r&W#6%&QkX!!_4##`)!1 !s#! x&!&"
          + " #Tf$!ayT!#D/a}!!:d!!:d!!:d!!:d!!:vH@kQ&!^h#*|$d)!!+!"
          + " fO!z&!!v#!!k%7!4!!g&{8!^*u&&$!{#[+!Lc3#C!  !%&M#"
          + " {&)#&#!,$t*!eE+XD!R2~(Eq1+4*rc!!#$#!7! !!& %$# +!,!!/#!$!^!!!* $%$#!#!#(#B%!$! "
          + " A{-)*5%(%u!#AV!K.l!P,m$r!PS%#*#Y!2f##h&}!Ox#p&t8S!N!.J%S$Y,&y1!S#;#}!:s%X!1+!.!!-N!.!|0!*+e!I5!1"
          + " A8A3!0 B6JBU)~h(d!zy7Z!fJ$6!$!r. !xj61[21x#!d#)Q##j7!#*!=!{/*j#2%##.)!R! Oqn!!_=!{8"
          + " (lV#!vT! (*2nR5$-!q^,Tz$`&6#(p+.8##81^%k#p#f&6J%`!,#P!0A*^$)!."
          + " (%!#Cq&{!RY!b-f#$[#)#/#!Yr!!me!t&!Q2"
          + " N*Z#:0%0#0#HR!l$f#@=O**0!@&x(k&,Z2%2(.(y%*-*?*[!2+.K2A%-*!t#n)2/%.(k!$!# 2#.(-,]$#R#6"
          + " !yV* !{V* &f!!v#yi&!QZ! +n!!R!u|$"
          + " $sns#p!*+*!$djk!=%0*8!d{v!|.S!^i!%#&#/###C#+8;#c##Ek$S!p,E,o!#@~]b!},%Y$e!1~%%#~#Tz$B~#&#I#1]c]!$#=#!$!!#+#$$!"
          + " /!$$#  !#!$!!$% !! %$#(#$#$$! "
          + " *#2,##%#2`#!$T`!I#[!cTc!%#yhh!Y!((#Zw(q!#U!#wVN|!^vT!n.#QsR#A%&#sQ)W!2$1Ud#$#)%!%7#($!#"
          + " #%*%!%$3!$!!  $%:mtj!!#cqS#:%:%_vl!*#P#/6@$XE!ho-N~%C$tti!r!*G4"
          + " !VV,p&#wk(?%!!jy&5$kS&Z0z:j!bXf!1!lcf!T!#sRg!W!8"
          + " #WRj!X!#3%[~NZ!4/%+%$$_}%z!%&V_Jt!!Zqi!?u$ e!X!&X!R!#0#%S!!B}5J,%%5Y&!*/!"
          + " a@!&A!#f!!f$}8!x#!!k?Q4${.!sE !X$!R+!$!_??!( ##&##&!X3"
          + " ,%{!#,(,#1DHn#I##%&#=#2w!#*u0P,Nm6c-|/%S$t8T#%$m36$!  9B)*$S%!)!~!!!]$ 0e!I5!S!"
          + " c!c!u!V#!|! q$~h(d!nh8Ej%#a)+y,!j$l3!/!!fa,!!m% *PF#4#$k(!  BX!&X!,7!P!!d!"
          + " &#(6%g-#*P(*k$.^#PW,=Y|R!$ty$m&(p+.8##2Do$k#p#f&6J%b!(22!0A*v!k$,%Ht#5:5:{!4:Q(y!#k!#!&!!!!!"
          + " ##-$!  &#e!#$%)#(#?#$#%$!#"
          + " &#k)#g(%U!WF@Xc%h!c$a!cCO*Z#:0%0#0#H6y$f#;#!=O**0!@&x(z7%2(.(y%*-*?*[!2+.K2A%-*!@*s!n)2/%.(k!$!#"
          + " 2#.(-,]$#^#as^3!A U#$YP/i],k#,(%vvm!g6j%Y):|!_)_!&ssg!&&! "
          + " N#!)!!!ysq!Y#+iQ!|#%s$]z&,W)!p!nW%CYdBV#YW8!cW^!b!g!"
          + " ![sf!t!&d^#u!*0%;a_LCTw@,*XSl!(&!!"
          + " (#!#A#!%-4+!uuk!`!&s]h#b#,.(*0+%$#xxq!o:6t}!!m~f!K!asi!8Hvj%m!#$%($!  #%L#$%D#$%($! "
          + " #%0#]!#$%g!%C(;pj(84(#(#(#(#(#(#(#(snC&"
          + "%&%&4(#(]Tu!(#$#!#0$gTi!I(@2!*XZ%I$!%%N#$k{#N%#zU%I$!%(nV-V#fWf#(#2%(#!#%!~if!=0zij!$#)%!%7#(#!#%%*%!%#&!&,(%((%EVK$##%$$!$$!"
          + "  !$!  4#c!@1Wb(%[#%*%t$!U) 6%&%I%&%)$$  A%X!#0#/%&#4%##*W/!eg3vq7s!G!ca="
          + " i!mf$!0io###*###7#(#!#%%+####&!0 #%-0((|Wm!&#!#H#!#&0+2wi###&*!%7#(#!#!#!&!  $*!%#)!("
          + " #$!( 1!b]~!^!6Tt-;#}!:s%V#! V!*@$xNg]$x#gb,nh8V*%a#klA!:(vdH`U7e!cX##_x#%Sq"
          + "$Bv/me#R.|g!se#,oY%0e_%p&cn)!e-T#R&Bz#BlSB@l@]i&:8*T!RR,B(&%&%&%##nQi!K2+!Vx&6$q}g!4#!,%+ad!]!.=*&a~b!;#%$!"
          + " !! !!  *(RZ.z!.#Q|W#b()!/_!#ya2 #lvg!7#*AWFg#`.!U6,Y!!a2"
          + " #gc%e!_7##.#(+!&(!v*d!_9!n*DZx$$t%!|{W!1D/bO!Q&TW%!Xs9"
          + " P%8a7!t##F)%(a!$q)!Xii3`&#Wmh!4,)#rkh!7%)$jxNr!%+*!#bn[#_6@V!#fzi!g!6"
          + " /[X$.###8#+#%%*###$0!,##$%+##1__.~!%#p,1]+R!#|!qlW!+#PWlP$#(#!$!b( !#%~!!/"
          + " $$ekm!2#L(@#xrNQ!# *h]h!$#!,)###@%#*+0*$vQT#!Ye$ i,m!"
          + " %c|&T#%+.+m7C#i^j!3#R!#afj!_!,+!saS#^!-Rp$!$!  $#9$!  7%%$! "
          + " &#+%$Iz#;.;V#!0,8#B#}+s!%Rm(I.T!,$,.#j!z#p&e2!.D1W(!/!=FLas#C_QC]#(w!+!/"
          + " /^HN#*#$%!aV6(pR!;.;pS#&#M#/TeZ!y#@(d#I%,$lT)[!(0(#&f`(B#-*-+!#"
          + " ,$~[g!z(476))rre!-#;#4#!#0%/i!r##ZpMS!{QC !Xbf!@#jRh!;,"
          + " !qUj!J!Qjm!:){^$.###V!###&*1%;#yT#?% #Rfh!J*-$^{l!C%7#/)pSm!(#!#O)! !! "
          + " )2+!VmS#Q#$YZO8|*Q!%+#bcs#b%%1$[Xh!9*5%Q!!vVh!C$ouS#o!*]!02#R_k!i!8+(TT(!&! "
          + " 4.}!0NnWe!.$mlR#B#+*!&Zdj!($! "
          + " ##0#,%SS%j$osJB`%Cbc?5#eyg!B2*!Ulr#M$^Zl!)%Q!%,%Wf(O*;.,(!#^uj!R##%#Y}!_!%##pQT#!{^*"
          + " t*%rmq#P(/%+*!!Qq&@!WX)S!#gwr#N* $|yh!V!=V!0&#xgf!G4"
          + "#!Ych!C!dkf!N#}nf!G*/!cii!K!tah!C!]th!m!!bni!;0Zu###)%!%7#(#!#%%*%!%#,%*!#%%3#S{f!G*G#{xf!A%+&WuR#j!6+#(#6,4!Qxg!C!Thl!]!!`jN[!#VQh!?("
          + " !X]o!n$$knh!30$:(#~tNG8"
          + " #er&o!(,#RR#Q!%0#XmNj!2-!rtg&rl&#wWj!V#Ud#)!uvf!S!#aXk!Y!%I!}Sh!;$`ao#g0B%#0/od$##3(9#*$!!"
          + " &)!$ %$!  (.+%#arf!5!iki!M#Q~i!:0+!Ucl!w!#z|(d!c-)#fsl!E@+!ggNP%ot!/#`!%#U.,#qv&74"
          + " $}z&.###!#Qd(A%%&]m(c!#@%,.+./#{UOg!T!%$WTs#B#72!#rdk!^!.+3|z#!#&(##$(!$! !!#!!#"
          + " !(-*%(##$&!&@6orj!U!= #snR#s!#+%nQT#!B"
          + " kd$t8D[%j#/jR$.###8#1%*###$0!###!%$%+0*!az!U!#aj$^!,?)pu$l!#G*J#G#0#(*!$We-[!0!@"
          + " #}zj!l!2+!WYg!W!#h[m!O*+!hQr#B+loj!+$!!#I#+$!!#$#+#!2!#jmf!A#"
          + " $mmZ!rX%m|X6_bD%_bD!arMo(*lUg!,#0#(#!#,#0#(#!#nSr#^!, #z|k!w!:"
          + " $qci!M##%!#ffLy;(Z!!j_l!l!x#z#;h%8#(h!9 )# &) &9 !# (!$! !!  !%$#!##(!#!$# !! &! !! "
          + " !$! !!#0!#!#!$) &* %!$!  !$@ 0!#!&!  #$$ },!M$!#3!&##$! !!  1#*l!!)$, -!!#!%V!X#2 5?"
          + " !( &S! %Idx#I$!%UDz!lX#!& M%#]0o! 5T! 4)2&6)2)2&9$ 2)T!)2)2)2%8%8$:%8%[/!#!!&l$!n`!"
          + " R!X#!  !&$  #$!!2#$T! 3! +!Sa1$7 K/ R(( )B 7# !% +! &! ),  $#%$)  #$! !* !!$I!p5!!Wl,"
          + " :^Z!KS(G|(,#0#(#!ps!V!~(7sw#Cvm7Cx#:af@!($!!)!7$# )( Wd#E+V6! !! !! n!! Yg))2)2)9!0U#"
          + " x#`%;m#!L 8#)$9 )# &) &8 &#  !&! &!#-!!(#&!!$! &!$&!#$!!)! ,!#!#!$) !+ %!$!#$4 )*"
          + " 3!!!! +%  %#!$! !!#!!  ##%&! !!!$!$!!!#!(&-!+!!p$|!! )!# !S#$#A#!(#$-  $$#!`#S!$2 5="
          + " &( !T! Y#Idx#N%#uE&vW#*$!^&)!1U&o! -!%$R!  )2&6)2)2&9$"
          + " 2)2/[#!;!2!!/!!#R2!X!cq#S!$!#!$ /!!7U! 3! +!- H$!%lmB8 K/ R(( )B 7! &% +!$#!&+ 9) +!"
          + " &) Y!!{4!!&]!t!UV7;nZ!KS(Gz(,#0#(#!ut!V!k&7sw#Cvm7Cn#:Ye@!($!!)!7$# )( O!_Z!"
          + " D#}L!BtT) !UM!B!T*!j0#}L!BtT) ";

  private UnicodeTables() {}

  static int[] category(String name) {
    return lookup(categories, CATEGORY_INDEX, name, true);
  }

  static int[] script(String name) {
    return lookup(scripts, SCRIPT_INDEX, name, false);
  }

  static int[] foldScript(String name) {
    return lookup(foldScript, FOLD_SCRIPT_INDEX, name, false);
  }

  static int[] foldCategory(String name) {
    return lookup(foldCategories, FOLD_CATEGORY_INDEX, name, false);
  }

  /**
   * Returns the cached table for {@code name}, decoding (or merging leaf categories when {@code
   * allowContainer} is true) and caching it if absent. Unlike {@link
   * ConcurrentMap#computeIfAbsent}, this performs a lock-free {@link ConcurrentMap#get} first
   * (avoiding synchronization on hash-bucket collisions), avoids locking or allocating a {@code
   * ReservationNode} on misses, and avoids recursive-update hazards when {@link #merge} resolves
   * leaf categories.
   */
  private static int[] lookup(
      ConcurrentMap<String, int[]> map, String index, String name, boolean allowContainer) {
    int[] table = map.get(name);
    if (table != null) {
      return table;
    }
    int offset = findOffset(index, name);
    if (offset >= 0) {
      table = Vlq.decodeRanges(DATA, offset);
    } else if (allowContainer && name.length() == 1) {
      table = makeContainer(name.charAt(0));
    }
    if (table == null) {
      return null;
    }
    int[] existing = map.putIfAbsent(name, table);
    return existing != null ? existing : table;
  }

  /**
   * Scans {@code index} without allocating and returns the offset for {@code name}, or {@code -1}
   * if absent. Requires every entry in {@code index} to have the form {@code "<name>:<offset> "}
   * with a mandatory trailing space.
   */
  private static int findOffset(String index, String name) {
    int nameLen = name.length();
    int i = 0;
    int n = index.length();
    while (i < n) {
      int colon = index.indexOf(':', i);
      int space = index.indexOf(' ', colon + 1);
      if (colon - i == nameLen && index.regionMatches(i, name, 0, nameLen)) {
        int off = 0;
        for (int j = colon + 1; j < space; j++) {
          off = off * 10 + (index.charAt(j) - '0');
        }
        return off;
      }
      i = space + 1;
    }
    return -1;
  }

  private static int[] makeContainer(char c) {
    switch (c) {
      case 'C':
        return merge("CcCfCoCs");
      case 'L':
        return merge("LlLmLoLtLu");
      case 'M':
        return merge("McMeMn");
      case 'N':
        return merge("NdNlNo");
      case 'P':
        return merge("PcPdPePfPiPoPs");
      case 'S':
        return merge("ScSkSmSo");
      case 'Z':
        return merge("ZlZpZs");
      default:
        return null;
    }
  }

  /**
   * Merges pairwise-disjoint 2-letter leaf categories concatenated in {@code subcats} into a
   * sorted, disjoint range table with O(1) bulk-advance for contiguous stride-1 runs. Because of
   * bulk-advance, triple boundaries may differ slightly from per-codepoint construction while
   * representing the exact same codepoint set.
   */
  private static int[] merge(String subcats) {
    int k = subcats.length() / 2;
    int[][] parts = new int[k][];
    int[] idx = new int[k];
    int[] cur = new int[k];
    for (int i = 0; i < k; i++) {
      int[] p = category(subcats.substring(i * 2, i * 2 + 2));
      parts[i] = p;
      cur[i] = p.length > 0 ? p[0] : Integer.MAX_VALUE;
    }
    int[] buf = new int[64 * 3];
    int outLen = 0;
    int runStart = -1;
    int runLast = -1;
    int runStride = -1;
    while (true) {
      int min = Integer.MAX_VALUE;
      int second = Integer.MAX_VALUE;
      int minIdx = -1;
      for (int i = 0; i < k; i++) {
        int v = cur[i];
        if (v < min) {
          second = min;
          min = v;
          minIdx = i;
        } else if (v < second) {
          second = v;
        }
      }
      if (minIdx < 0) {
        break;
      }
      int[] p = parts[minIdx];
      int pi = idx[minIdx];
      int hi = p[pi + 1];
      int stride = p[pi + 2];
      int end = min;
      if (stride == 1 && hi < second && hi > min) {
        end = hi;
        if (runStart == -1) {
          runStart = min;
          runStride = 1;
        } else if (min == runLast + 1 && (runStride == 1 || runStride == -1)) {
          runStride = 1;
        } else {
          buf = appendTriple(buf, outLen, runStart, runLast, runStride);
          outLen += 3;
          runStart = min;
          runStride = 1;
        }
        runLast = end;
      } else {
        if (runStart == -1) {
          runStart = min;
        } else if (runStride == -1) {
          runStride = min - runLast;
        } else if (min - runLast != runStride) {
          buf = appendTriple(buf, outLen, runStart, runLast, runStride);
          outLen += 3;
          runStart = min;
          runStride = -1;
        }
        runLast = min;
      }
      if (end == hi) {
        pi += 3;
        idx[minIdx] = pi;
        cur[minIdx] = pi < p.length ? p[pi] : Integer.MAX_VALUE;
      } else {
        cur[minIdx] = end + stride;
      }
    }
    if (runStart != -1) {
      buf = appendTriple(buf, outLen, runStart, runLast, runStride);
      outLen += 3;
    }
    return Arrays.copyOf(buf, outLen);
  }

  private static int[] appendTriple(int[] buf, int outLen, int lo, int hi, int stride) {
    if (outLen + 3 > buf.length) {
      buf = Arrays.copyOf(buf, buf.length * 2);
    }
    buf[outLen] = lo;
    buf[outLen + 1] = hi;
    buf[outLen + 2] = stride == -1 ? 1 : stride;
    return buf;
  }

  /**
   * Stateless little-endian base-45 VLQ decoder over printable ASCII [{@code 32}, {@code 126}]
   * excluding quotes, angle brackets, and backslash. Digit values {@code [0, 44]} terminate the
   * integer; {@code [45, 89]} emit {@code d - 45} and continue.
   */
  private static final class Vlq {
    private static int decodeDigit(char c) {
      int d = c - 32;
      if (c > '\\') {
        return d - 5;
      } else if (c > '>') {
        return d - 4;
      } else if (c > '<') {
        return d - 3;
      } else if (c > '\'') {
        return d - 2;
      } else if (c > '"') {
        return d - 1;
      }
      return d;
    }

    private static int decodeVlq(String data, int[] pos) {
      int result = 0;
      int mult = 1;
      int i = pos[0];
      while (true) {
        int d = decodeDigit(data.charAt(i++));
        if (d < 45) {
          pos[0] = i;
          return result + d * mult;
        }
        result += (d - 45) * mult;
        mult *= 45;
      }
    }

    /**
     * Decodes {@code count} delta-encoded {@code (lo, hi, stride)} triples starting at {@code
     * offset}. Each triple stores {@code (gap << 1) | (stride != 1)}, {@code (hi - lo) / stride},
     * and (when bit 0 is set) {@code stride - 2}.
     */
    static int[] decodeRanges(String data, int offset) {
      int[] pos = new int[] {offset};
      int count = decodeVlq(data, pos);
      int[] out = new int[count * 3];
      int prev = -1;
      for (int i = 0; i < count * 3; i += 3) {
        int tag = decodeVlq(data, pos);
        int lo = prev + 1 + (tag >>> 1);
        int span = decodeVlq(data, pos);
        int stride = (tag & 1) == 0 ? 1 : decodeVlq(data, pos) + 2;
        int hi = lo + span * stride;
        out[i] = lo;
        out[i + 1] = hi;
        out[i + 2] = stride;
        prev = hi;
      }
      return out;
    }

    /**
     * Decodes {@code count} delta-encoded {@code (lo, hi, delta)} case-fold triples with
     * zigzag-encoded signed {@code delta}.
     */
    static int[] decodeFoldRanges(String data) {
      int[] pos = new int[] {0};
      int count = decodeVlq(data, pos);
      int[] out = new int[count * 3];
      int prev = -1;
      for (int i = 0; i < count * 3; i += 3) {
        int lo = prev + 1 + decodeVlq(data, pos);
        int hi = lo + decodeVlq(data, pos);
        int zz = decodeVlq(data, pos);
        out[i] = lo;
        out[i + 1] = hi;
        out[i + 2] = (zz >>> 1) ^ -(zz & 1);
        prev = hi;
      }
      return out;
    }
  }

  static final class CaseOrbit {
    static final int MIN_FOLD = 0x0041;

    static final int MAX_FOLD = 0x1E943;

    private static final String DATA =
        "r*f!;e!(+d!  l^* (d!  {- (d!_! RE,8e!!(e!  fi) %d!  ZX* 2d!!(d!  c& S! #& !1 !Q!   b& &  "
            + " `/  p*  a+ $   X+ !  !V+ ! ! i$  ~*  R+ !   V+  Z+  `%  c+  _+ !   ])  mRN  c+  g+ "
            + " u&  i+ &   q+ !   q+#!   q+ !  !o+ $   s+ ! #! ! h#%!#  $ !#  $ !#  $ 1   h$ 3 !!# "
            + " $ !   _%  g# K   t&!3 ( uo, !   [)  oo, !pp, !   o*  T$  X$ +   ]o,  Vo,  Zo,  `+ "
            + " W+!!U+! }*! Q+  xuM$ U+  puM! Y+  {vM  VtM  buM! ^+  b+  buM  gm,  [uM# b+! sm, "
            + " f+# h+! yvM% yvM  tl,# p+! `uM  p+$ ZtM  p+  S$ !n+  W$& r+, ^sM  WsMq$ s$N$ #!"
            + " $#u&! X&( q!!#o!! x#!!v#  kW) 2e!! c! )e!  p! #n!  xV)  d!  a! !d!  x# !d!  V!  vT)"
            + "  d#  d!  eF #d!  P  W#  # #d!  B !d!  Ue) !d!  w# !u#  2  s#  k!$ T#  c#  1 9   v$ "
            + " j$  0  W&  T%  ]%!!   / ! !#t& 1k$ Ce! !d!  jW(  d!  hW( *d!  UW( !d! !QW( (d!  sV("
            + " %d! 1j$ !   #  pU( A *Y!   B /   A V# !IW#,IV#Wd!IxX)! xX)& xX)#Nq}###q}#|0t!_cJ"
            + " &2#&1dT! |X(  zX(  hX(  dX(  #  fX(  WX(  qU(  cwF ! &Np}###p}#V% `zF$ it$2 n|Fi#V#"
            + "   #  l# W! & m## [ii#!V#  )2 )1 &2#&1#)2 )1 )2 )1 &2#&1$ 2! 2! 2! 2! 1! 1! 1! 1 )2"
            + " )1 !_$ $w$ !f% !q& !~% !m&#)2 )1 )2 )1 )2 )1 !2! 4%!1 !^$  3! |Y)% 4%$v$  3$!2!"
            + " jW)%!1 !e%%!2! wV)! 0#!1 !}%  /( 4%!p& !l&  3m( hf)$ ~_*  mY*( ]!? [!31D 1C$! X4;X!"
            + " ;W!`LS!W# S!V# !   fm,  ht$  sl,  to,  no, &   Uo,  rm,  [o,  Yo,!! !! )!op, Z# )$"
            + " $! .IwX)! wX)& wX)t_1+   #  dwF E 4? ~#/ #b! +$   _zF + $!   UtM#$   W#!5   auM "
            + " wuM  ouM  ZuM  auM! VsM  YtM  ]sM  ]M 1   V#  _uM  m|F $   zvM 1   lRN  xvM% xvM4!"
            + " |4!g!( [M:!f!#t!^cJ}Q,! a9;e!(;d!e=Ku!"
            + " Kt!W#Gu!%Gt!l#,s!!0s!!(s!!!s!!,r!!0r!!(r!!!r!gJV!x#/V!w#T#7e!,7d!Xd!Ce! Cd!qu,Ce!"
            + " Cd!D:Z!#:Y!kZ0! ($ !! #! 7) #/ 7 oRq#kY!Ei! Eh!";

    static final int[] FOLD_RANGES = Vlq.decodeFoldRanges(DATA);

    private CaseOrbit() {}
  }
}
