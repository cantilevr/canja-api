update platform.event_publication
   set event_type = replace(event_type, 'com.lumeserve.api.', 'pt.canja.api.')
 where event_type like 'com.lumeserve.api.%';
