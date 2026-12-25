const hex=/^[0-9a-f]{32}$/;
function reply(body,status=200){
 return new Response(body,{status,headers:{"content-type":"text/plain; charset=utf-8","cache-control":"no-store","X-Content-Type-Options":"nosniff"}});
}
export default {async fetch(req,env){
 const path=new URL(req.url).pathname;
 if(req.method==="GET"&&path==="/")return reply("JJTH Looks  /  v2\n\nMultiplayer cosmetic relay for JJTH Client.\nEnable Online sync in Display. Both players need the same version.\n\nTemporary room and player IDs and encrypted looks expire after 30 seconds without a refresh. Expired rows are removed on subsequent writes.\nNo public player directory.");
 if(path!=="/v2/sync"||req.method!=="POST")return reply("Not found",404);
 if(req.headers.get('content-type')!=='application/octet-stream'||Number(req.headers.get('content-length')||0)>41400)return reply("Invalid request",400);
 const body=await req.text();
 if(body.length>41400)return reply("Too large",413);
 const parts=body.split("\n"),[op,r,a,s,h,art]=parts;
 if(!Object.hasOwn({art:1,push:1,pull:1,touch:1,leave:1},op)||parts.length!==({art:4,push:6,pull:3,touch:4,leave:4})[op]||!hex.test(r)||!hex.test(a)||(op!=="pull"&&!hex.test(s)))return reply("Invalid message",400);
 const sql=(q,...v)=>env.DB.prepare(q).bind(...v), now=Date.now(), cutoff=now-30000;
 if(op==="art"){
  const row=await sql("SELECT art FROM looks WHERE room=? AND actor=? AND tag=? AND seen>?",r,a,s,cutoff).first();
  return row?reply(row.art):reply("Expired",410);
 }
 if(op==="leave"){
  await sql("DELETE FROM looks WHERE room=? AND actor=? AND session=?",r,a,s).run();
  return reply("JJTH2\n");
 }
 const queries=[];
 if(op==="push"){
  if(!/^[A-Za-z0-9+/]{51}=$/.test(h)||(art!==""&&(art.length!==41000||!/^[A-Za-z0-9+/]{40998}==$/.test(art))))return reply("Invalid look",400);
  const tag=art?crypto.randomUUID().replaceAll("-",""):"-";
  queries.push(sql(`INSERT INTO looks VALUES (?,?,?,?,?,?,?,?) ON CONFLICT(room,actor) DO UPDATE SET
   session=excluded.session,head=excluded.head,tag=CASE WHEN excluded.art=looks.art THEN looks.tag ELSE excluded.tag END,
   art=excluded.art,began=excluded.began,seen=excluded.seen WHERE looks.session=excluded.session OR looks.seen<=?`,r,a,s,h,tag,art,now,now,now-9500));
 }else if(op==="touch"){
  queries.push(sql("UPDATE looks SET seen=? WHERE room=? AND actor=? AND session=? AND seen>?",now,r,a,s,cutoff));
 }
 if(queries.length)queries.push(sql("DELETE FROM looks WHERE (room,actor) IN (SELECT room,actor FROM looks WHERE seen<=? LIMIT 48)",cutoff));
 queries.push(sql("SELECT actor,head,tag,began FROM looks WHERE room=? AND actor<>? AND seen>? ORDER BY seen DESC LIMIT 320",r,a,cutoff));
 const res=await env.DB.batch(queries);
 if(queries.length>1&&!res[0].meta.changes)return reply("Rejoin",op==="touch"?410:409);
 return reply("JJTH2\n"+res.at(-1).results.map(x=>x.actor+" "+x.head+" "+Math.max(0,Math.min(10000,now-x.began))+" "+x.tag+"\n").join(""));
}};
