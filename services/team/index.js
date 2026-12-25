const reply=s=>new Response(s,{headers:{"Content-Type":"text/plain; charset=utf-8","Cache-Control":"no-store"}});
export default {async fetch(req,env){
 const path=new URL(req.url).pathname;
 if(req.method==="GET"&&path==="/")return reply("JJTH Team Rewards\n\nOpen JJTH Client → Wallet → Redeem.\nOne reward of 999,999 coins per account. Keep your code private.\n\nTo prevent repeat claims we retain a code hash, a pseudonymous account ID and a transaction ID.");
 if(path!=="/claim"||req.method!=="POST"||req.headers.get("content-type")!=="application/octet-stream"||Number(req.headers.get("content-length")||0)>160)return reply("invalid");
 const parts=(await req.text()).split("\n");
 if(parts.length!==3)return reply("invalid");
 const [code,account,receipt]=parts;
 if(!/^JJTHTEAM[A-HJ-NP-Z2-9]{16}$/.test(code)||!/^[a-f0-9]{64}$/.test(account)||!/^[a-f0-9]{32}$/.test(receipt))return reply("invalid");
 const digest=await crypto.subtle.digest("SHA-256",new TextEncoder().encode(code));
 const ticket=Array.from(new Uint8Array(digest),n=>n.toString(16).padStart(2,'0')).join("");
 let codes;
 try { const list=JSON.parse(env.TEAM_CODE_HASHES || "[]"); if(!Array.isArray(list)||!list.every(x=>typeof x==="string"&&/^[a-f0-9]{64}$/.test(x)))return reply("invalid"); codes=new Set(list); } catch { return reply("invalid"); }
 if(!codes.has(ticket))return reply("invalid");
 const result=await env.DB.batch([
  env.DB.prepare("INSERT OR IGNORE INTO claims(ticket,account,receipt) VALUES(?,?,?)").bind(ticket,account,receipt),
  env.DB.prepare("SELECT ticket,receipt FROM claims WHERE account=?").bind(account)
 ]);
 const row=result[1].results[0];
 return reply(!row?"used":row.ticket===ticket&&row.receipt===receipt?"reward "+receipt:"claimed");
}};
