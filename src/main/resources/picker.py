import sys
import logging
from sippy.Time.Timeout import Timeout
from sippy.SipStack import SipStack
from sippy.SipConf import SipConf
from sippy.SipURI import SipURI
from sippy.SipCallId import SipCallId
from sippy.CCSEngine import CCSEngine # Required for running the stack
from sippy.SipClient.UasUserAgent import UasUserAgent # Base class for receiving calls
from sippy.SipRegistration.SipRegs import SipRegs # For handling registration

# --- Configuration (using details provided) ---
LOCAL_IP = "127.0.0.1"
LOCAL_PORT = 5060
RTP_PORT = 4000 
SIP_ID = "300"
SIP_PASSWORD = "300pass"
SIP_SERVER_HOST = "127.0.0.1" 

# Set up logging
logging.basicConfig(level=logging.INFO, format='%(asctime)s - %(levelname)s: %(message)s')

# --- SipConf Setup ---
SipConf.my_addr = LOCAL_IP
SipConf.my_port = LOCAL_PORT
SipConf.username = SIP_ID
SipConf.password = SIP_PASSWORD

# --- User Agent Class for Auto-Answering ---
class AutoAnswerUserAgent(UasUserAgent):
    
    # The UasUserAgent base class requires a new_call method to be defined
    # It receives the request and must decide how to handle it.
    def new_call(self, req, lconf, remote_ua_name):
        """
        Entry point for every new incoming SIP dialog (like an INVITE).
        """
        logging.info(f"Received INVITE from {req.getHFBody('From').getUri().host}. Auto-answering...")

        # 1. Build SDP payload
        sdp = (
            "v=0\r\n"
            f"o={SIP_ID} 0 0 IN IP4 {LOCAL_IP}\r\n"
            "s=AutoAnswerClient\r\n"
            f"c=IN IP4 {LOCAL_IP}\r\n"
            "t=0 0\r\n"
            f"m=audio {RTP_PORT} RTP/AVP 0\r\n"
            "a=rtpmap:0 PCMU/8000\r\n"
        )
        
        # 2. Automatically send 200 OK with SDP
        # In the sippy framework, returning (200, sdp) from the handler 
        # signals the stack to immediately generate and send the 200 OK.
        
        logging.info(f"Call answered with 200 OK. RTP expected on port {RTP_PORT}")

        return (200, sdp, self.handle_call_established, self.handle_call_failed)

    def handle_call_established(self, ua, req):
        """
        Called when the 200 OK is acknowledged by the remote party (on ACK).
        This is where your media receiver should start.
        """
        if req.getMethod() == 'ACK':
            logging.info("Received ACK. Call established! Starting media receiver.")
        elif req.getMethod() == 'BYE':
            logging.info("Received BYE. Terminating call.")
            # Stop media receiver here
            return (200, None) # Send 200 OK to BYE
            
    def handle_call_failed(self, ua, req):
        """
        Called if the call fails or terminates unexpectedly.
        """
        logging.warning("Call failed or terminated unexpectedly.")


# --- Main Execution ---
def register_and_start(stack):
    """
    Handles registration and starts the main event loop.
    """
    
    # 1. Define the URI we are registering
    register_uri = SipURI(SIP_SERVER_HOST, port=LOCAL_PORT)
    
    # 2. Create the registration module
    regs = SipRegs(stack)

    # 3. Add the registration request
    # This tells the server: "I am user 300, and you can reach me at 127.0.0.1:5060"
    regs.register_on(
        reg_uri=register_uri,
        aors=[f'sip:{SIP_ID}@{SIP_SERVER_HOST}'],
        expire=3600, # Register for 1 hour
        luri=SipURI(SIP_ID, host=LOCAL_IP, port=LOCAL_PORT),
        authname=SIP_ID,
        password=SIP_PASSWORD
    )
    logging.info(f"Attempting to REGISTER ID {SIP_ID} with {SIP_SERVER_HOST}...")

    # 4. Start the event engine
    CCSEngine.global_engine.run()


def main():
    
    # 1. Initialize the SIP Stack
    global_config = {}
    SipConf.setConfiguration(global_config)
    SipConf.started_ts = Timeout.get_time()
    
    # The core stack instance
    stack = SipStack(SipConf)
    
    # 2. Set the User Agent (UAS) callback to our auto-answer logic
    # This tells the stack to use our AutoAnswerUserAgent for incoming calls.
    stack.setHandlers({'INVITE': AutoAnswerUserAgent.new})

    # 3. Run the registration and start the event loop
    logging.info(f"Stack is running on {LOCAL_IP}:{LOCAL_PORT}. Waiting for INVITE...")
    register_and_start(stack)


if __name__ == '__main__':
    try:
        main()
    except KeyboardInterrupt:
        logging.info("Client service stopped by user.")
        # Clean shutdown (though CCSEngine.run() might need a more complex signal handler)
        sys.exit(0)