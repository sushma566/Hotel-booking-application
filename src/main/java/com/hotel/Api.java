package com.hotel;
import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;import org.springframework.http.HttpStatus;import org.springframework.security.crypto.password.PasswordEncoder;import org.springframework.security.oauth2.jwt.*;import org.springframework.security.oauth2.jose.jws.MacAlgorithm;import java.time.*;import java.util.*;import java.security.Principal;
@RestController @RequestMapping("/api") class Api {final Accounts a;final Rooms r;final Bookings b;final BookingService s;final PasswordEncoder p;final JwtEncoder jwt;Api(Accounts a,Rooms r,Bookings b,BookingService s,PasswordEncoder p,JwtEncoder j){this.a=a;this.r=r;this.b=b;this.s=s;this.p=p;jwt=j;}
 record Login(String username,String password){} record Request(Long roomId,LocalDate arrival,LocalDate departure){} record Status(String status){}
 @PostMapping("/auth/register") void register(@RequestBody Login l){if(l.username()==null||l.username().isBlank()||l.password()==null||l.password().length()<8)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Username and 8 character password required");if(a.findByUsername(l.username()).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT);a.save(new Account(l.username(),p.encode(l.password()),"CUSTOMER"));}
 @PostMapping("/auth/login") Map<String,String> login(@RequestBody Login l){Account u=a.findByUsername(l.username()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));if(l.password()==null||!p.matches(l.password(),u.password))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);var claims=JwtClaimsSet.builder().subject(u.username).issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(3600)).claim("role",u.role).build();return Map.of("token",jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue(),"role",u.role);}
 @GetMapping("/rooms") List<Room> rooms(){return r.findAll();}
 @PostMapping("/bookings") Booking book(@RequestBody Request q,Principal u){return s.create(q.roomId(),q.arrival(),q.departure(),u.getName());}
 @GetMapping("/bookings") List<Booking> mine(Principal u){return b.findByCustomer(u.getName());}
 @PostMapping("/bookings/{id}/cancel") Booking cancel(@PathVariable Long id,Principal u){return s.change(id,u.getName(),"CANCELLED",false);}
 @GetMapping("/staff/bookings") List<Booking> all(){return b.findAll();}
 @PostMapping("/staff/bookings/{id}/status") Booking status(@PathVariable Long id,@RequestBody Status q,Principal u){return s.change(id,u.getName(),q.status(),true);}
 @PostMapping("/admin/rooms") Room add(@RequestBody Room room){if(room.price<=0||room.hotel==null||room.number==null||room.type==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);room.id=null;return r.save(room);}
 @GetMapping("/admin/users") List<Account> users(){return a.findAll();}
}
